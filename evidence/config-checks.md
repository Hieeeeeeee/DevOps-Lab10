# Kiểm tra cấu hình Capstone

- Docker Compose v5.8.1: `docker compose -f docker-compose-infra.yml --profile '*' config -q` thoát 0. Kiểm tra liệt kê đủ 9 services: app, Jenkins, Nexus, SonarQube, Elasticsearch, Logstash, Kibana, Prometheus và Grafana.
- JenkinsCI lint v2.4.0: `jenkins-lint Jenkinsfile` thoát 0.

Đây là kết quả kiểm tra cấu hình trên Windows. Chưa có lượt Jenkins chạy toàn pipeline hoặc stack container hoạt động.
