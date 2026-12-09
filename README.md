# Lab 10 — Capstone Student Manager

Ứng dụng quản lý sinh viên dùng Java 17, Spring Boot 3.5, Maven và H2 in-memory. Quy trình thực hành nối code, kiểm thử, đóng gói, xuất bản artifact, chạy ứng dụng và đọc dữ liệu giám sát. H2 tạo lại dữ liệu mẫu khi khởi động.

## Chạy và kiểm thử local

Cần JDK 17 trở lên và Maven 3.9 trở lên. Chạy từ thư mục gốc.

```text
mvn -B verify
java -jar target/student-manager-1.0.0-SNAPSHOT.jar
```

Maven chạy bảy test JUnit với Spring MockMvc và H2. Báo cáo nằm trong `target/surefire-reports/` và `target/site/jacoco/`. Mở terminal khác để xem HTTP thật.

[Kết quả kiểm chứng đã chạy](evidence/verification.md)

```text
curl http://127.0.0.1:8080/api/students
curl http://127.0.0.1:8080/actuator/health
curl http://127.0.0.1:8080/actuator/prometheus
npx --yes newman@6.2.1 run postman/student-manager.postman_collection.json
```

| Phương thức | Đường dẫn | Mục đích |
|---|---|---|
| GET | `/api/students` | Danh sách và tổng số sinh viên |
| GET | `/api/students/{id}` | Lấy theo ID nội bộ |
| GET | `/api/students/search?q=linh` | Tìm theo tên, không phân biệt hoa thường |
| POST | `/api/students` | Tạo từ `studentId`, `name`, `age`, `grade` |
| PUT | `/api/students/{id}` | Cập nhật thông tin |
| DELETE | `/api/students/{id}` | Xóa trong DB thực hành |
| GET | `/api/students/health` | Kiểm tra API đang chạy |

Validation trả HTTP 400 cho dữ liệu thiếu hoặc sai miền giá trị. ID không tồn tại trả 404. DB ngăn trùng `studentId`, API trả 409. Newman tạo bản ghi thử có mã riêng cho từng lần chạy, kiểm tra CRUD rồi xóa bản ghi đó.

## Docker và giám sát

Dùng máy Linux có Docker Compose v2. Dừng tiến trình Java local nếu nó đang giữ cổng 8080. Chạy từng nhóm dịch vụ theo tài nguyên, nhất là khi máy có 8 GB RAM.

```bash
mvn -B verify
docker build -t student-manager:local .
docker compose -f docker-compose-infra.yml up -d --wait app
curl --fail http://127.0.0.1:8080/actuator/health
docker compose -f docker-compose-infra.yml --profile metrics up -d prometheus grafana
```

- **Prometheus**, cổng 9090. Kiểm tra target `student-manager` ở trạng thái Up, truy vấn `up{job="student-manager"}`.
- **Grafana**, cổng 3000. Datasource Prometheus được provision sẵn. Dùng truy vấn `jvm_memory_used_bytes` hoặc `rate(http_server_requests_seconds_count[1m])` để xem JVM và số yêu cầu. Cấu hình tài khoản trong môi trường riêng.
- **ELK**. Chạy `docker compose -f docker-compose-infra.yml --profile logs up -d elasticsearch logstash kibana` trên máy đủ RAM. Logstash đọc log ứng dụng từ volume. Tạo data view `student-manager-*` trong Kibana ở cổng 5601. Elasticsearch dùng mạng Compose riêng cho bài thực hành, không mở cổng host.
- Khi xong, chạy `docker compose -f docker-compose-infra.yml --profile ci --profile metrics --profile logs down`. Dữ liệu Jenkins/Nexus/Grafana được giữ trong volume.

## Jenkins và bàn giao

Khởi động nhóm CI bằng `docker compose -f docker-compose-infra.yml --profile ci up -d jenkins nexus sonarqube` trên máy phù hợp. Jenkins controller cổng 8070, Nexus cổng 8081 và SonarQube cổng 9000. Cấu hình Jenkins Pipeline from SCM dùng `Jenkinsfile`. Cài plugin Pipeline, Git, JUnit, Credentials Binding và SonarQube Scanner. Gắn một agent Linux nhãn `capstone-linux` có Git, JDK, Maven, Docker, Node và cURL. Đặt agent trên máy Linux chạy Compose để các URL loopback trong pipeline trỏ đúng dịch vụ.

Lần chạy mặc định build, test và lưu artifact. Bật từng tham số sau khi chuẩn bị dịch vụ tương ứng. `RUN_SONAR` cần cấu hình SonarQube `capstone-sonar` có token lưu trong Jenkins. `PUBLISH_NEXUS` cần credential `capstone-nexus`. `PUSH_DOCKER` cần credential `capstone-dockerhub` và image đích thuộc namespace đã cấp quyền. `DEPLOY_LOCAL` chạy deployment và Newman. Khi smoke test thất bại, script thử khôi phục image trước đó nếu có. `CHECK_MONITORING` kiểm tra target Prometheus đã bật.

Dùng Project/Issue của nhóm để ghi giả thuyết, liên kết PR và kết quả test. Khi phát hiện lỗi, tạo hoặc cập nhật Issue bằng log thật, sửa qua PR rồi liên kết lượt build mới. Review phải do thành viên thật thực hiện.

| Phần rubric | Trạng thái kiểm chứng |
|---|---|
| Code, GitHub, Git Flow | Có mã và lịch sử repo. Git Flow theo nhóm và Issue/PR vẫn cần hoạt động thực tế |
| Jenkins CI và SonarQube | Có pipeline và cấu hình. Cần lượt chạy Jenkins và báo cáo SonarQube |
| Nexus và Docker Hub | Có các bước publish tùy chọn, cần dịch vụ và credential riêng để chạy |
| Deploy | JAR local trả HTTP và metric đúng. Còn cần kiểm chứng trên Docker engine |
| Newman | 9 request và 18 assertions đã qua với JAR đang chạy |
| DAST và vòng phản hồi | DAST chưa được triển khai. Cần lưu bằng chứng thật từ hoạt động nhóm và giám sát |
