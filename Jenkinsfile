pipeline {
    agent { label 'capstone-linux' }
    options {
        skipDefaultCheckout()
        disableConcurrentBuilds()
        timeout(time: 25, unit: 'MINUTES')
    }
    parameters {
        booleanParam(name: 'RUN_SONAR', defaultValue: false, description: 'Chạy phân tích trên SonarQube đã cấu hình')
        booleanParam(name: 'PUBLISH_NEXUS', defaultValue: false, description: 'Đưa JAR lên Nexus đã chuẩn bị')
        booleanParam(name: 'BUILD_IMAGE', defaultValue: false, description: 'Build Docker image')
        booleanParam(name: 'PUSH_DOCKER', defaultValue: false, description: 'Đưa image lên Docker Hub của nhóm')
        booleanParam(name: 'DEPLOY_LOCAL', defaultValue: false, description: 'Triển khai app trên máy Jenkins agent')
        booleanParam(name: 'CHECK_MONITORING', defaultValue: false, description: 'Xác minh Prometheus đang scrape app đã triển khai')
        string(name: 'NEXUS_REPOSITORY_URL', defaultValue: 'http://127.0.0.1:8081/repository/maven-snapshots/')
        string(name: 'DOCKER_HUB_IMAGE', defaultValue: '', description: 'namespace/student-manager')
    }
    environment {
        JAR_PATH = 'target/student-manager-1.0.0-SNAPSHOT.jar'
        COMPOSE_FILE = 'docker-compose-infra.yml'
    }
    stages {
        stage('Plan') {
            steps {
                echo 'Đọc checklist và Issue đã được nhóm đưa vào kế hoạch.'
            }
        }
        stage('Code') {
            steps {
                checkout scm
                script {
                    env.IMAGE_TAG = sh(script: 'git rev-parse --short=12 HEAD', returnStdout: true).trim()
                }
            }
        }
        stage('Build') {
            steps { sh 'mvn -B clean compile' }
        }
        stage('Test') {
            steps {
                sh 'mvn -B verify'
            }
            post {
                always { junit testResults: 'target/surefire-reports/TEST-*.xml', allowEmptyResults: true }
            }
        }
        stage('SAST') {
            when { expression { params.RUN_SONAR } }
            steps {
                withSonarQubeEnv('capstone-sonar') {
                    sh 'mvn -B org.sonarsource.scanner.maven:sonar-maven-plugin:sonar -Dsonar.projectKey=devops-lab10'
                }
            }
        }
        stage('Package') {
            steps { archiveArtifacts artifacts: 'target/*.jar', fingerprint: true }
        }
        stage('Publish Nexus') {
            when { expression { params.PUBLISH_NEXUS } }
            steps {
                withCredentials([usernamePassword(credentialsId: 'capstone-nexus', usernameVariable: 'NEXUS_USERNAME', passwordVariable: 'NEXUS_PASSWORD')]) {
                    sh '''
                        mvn -B -s ops/nexus-settings.xml deploy:deploy-file \
                            -Dfile="$JAR_PATH" -DpomFile=pom.xml \
                            -DrepositoryId=capstone-nexus -Durl="$NEXUS_REPOSITORY_URL"
                    '''
                }
            }
        }
        stage('Docker Build') {
            when { expression { params.BUILD_IMAGE || params.DEPLOY_LOCAL || params.PUSH_DOCKER } }
            steps { sh 'docker build -t "student-manager:$IMAGE_TAG" .' }
        }
        stage('Docker Push') {
            when { expression { params.PUSH_DOCKER } }
            steps {
                withCredentials([usernamePassword(credentialsId: 'capstone-dockerhub', usernameVariable: 'REGISTRY_USERNAME', passwordVariable: 'REGISTRY_TOKEN')]) {
                    sh '''
                        set -eu
                        case "$DOCKER_HUB_IMAGE" in
                            "$REGISTRY_USERNAME/"*) ;;
                            *) echo 'DOCKER_HUB_IMAGE must use the configured namespace'; exit 1 ;;
                        esac
                        registry_config=$(mktemp -d)
                        trap 'docker --config "$registry_config" logout > /dev/null 2>&1; rm -f "$registry_config/config.json"; rmdir "$registry_config"' EXIT
                        set +x
                        printf '%s' "$REGISTRY_TOKEN" | docker --config "$registry_config" login -u "$REGISTRY_USERNAME" --password-stdin
                        docker tag "student-manager:$IMAGE_TAG" "$DOCKER_HUB_IMAGE:$IMAGE_TAG"
                        docker --config "$registry_config" push "$DOCKER_HUB_IMAGE:$IMAGE_TAG"
                    '''
                }
            }
        }
        stage('Deploy') {
            when { expression { params.DEPLOY_LOCAL } }
            steps { sh 'sh ops/deploy.sh "student-manager:$IMAGE_TAG"' }
        }
        stage('API Test') {
            when { expression { params.DEPLOY_LOCAL } }
            steps {
                sh '''
                    mkdir -p reports
                    npx --yes newman@6.2.1 run postman/student-manager.postman_collection.json \
                        --reporters cli,junit --reporter-junit-export reports/newman.xml
                '''
            }
            post {
                always { junit testResults: 'reports/newman.xml', allowEmptyResults: true }
            }
        }
        stage('Monitor') {
            when { expression { params.DEPLOY_LOCAL && params.CHECK_MONITORING } }
            steps {
                sh '''
                    curl -fsS http://127.0.0.1:8080/actuator/prometheus -o reports/metrics.prom
                    curl -fsS http://127.0.0.1:9090/api/v1/targets -o reports/prometheus-targets.json
                    node -e "const targets=require('./reports/prometheus-targets.json').data.activeTargets; if(!targets.some(t=>t.labels.job==='student-manager' && t.health==='up')) process.exit(1);"
                '''
            }
        }
    }
    post {
        always {
            archiveArtifacts artifacts: 'reports/**', allowEmptyArchive: true
            echo 'Feedback: dùng URL lần chạy và báo cáo thực để tạo hoặc cập nhật Issue của nhóm.'
        }
    }
}
