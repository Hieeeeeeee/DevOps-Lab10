# Kiểm chứng Capstone ngày 09/12/2026

Các kết quả dưới đây được ghi từ lần chạy trên Windows. Maven dùng JDK 21 và biên dịch với `release 17`.

| Kiểm tra | Kết quả thực tế |
|---|---|
| `mvn -B -ntp verify` | `BUILD SUCCESS`. JUnit chạy 7 test, 0 thất bại, 0 lỗi, 0 bỏ qua. Sinh báo cáo JaCoCo và đóng gói JAR Spring Boot |
| `java -jar … --server.port=0` | JAR khởi động trên loopback, `/actuator/health` trả `UP`, `/actuator/prometheus` có `jvm_memory_used_bytes` |
| Newman 6.2.1 trên JAR đang chạy | 9 request, 9 test script, 18 assertions đều qua. Quan sát HTTP 200 cho health/list/read/search/update/delete, 201 khi tạo, 400 với đầu vào không hợp lệ và 404 sau khi xóa. Báo cáo lần chạy ở `target/newman.xml` |
| Cấu hình tĩnh | PyYAML đọc Compose (9 service), Prometheus và datasource Grafana. Các cổng host khai báo trong Compose đều chỉ bind trên loopback. XML parser đọc POM và Maven settings |
| Script và collection | `bash -n ops/deploy.sh` qua. JSON của Postman và JavaScript của 9 request qua kiểm tra cú pháp |

## Rubric và phần cần kiểm chứng thêm

- Có ứng dụng REST CRUD, tìm kiếm, H2, Actuator và kiểm thử tích hợp. Phần Git Flow nhóm, Project board, PR và review cần thao tác của các thành viên thật.
- Jenkins, SonarQube, Nexus, Docker Hub và Compose cần môi trường có Docker cùng thông tin xác thực riêng. Báo cáo dashboard Prometheus/Grafana, ELK, lượt rollback và vòng lặp Issue–PR–build chưa được kiểm chứng trên stack.
- Hạng mục DAST và báo cáo tương ứng còn thiếu.
