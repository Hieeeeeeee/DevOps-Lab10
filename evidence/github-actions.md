# Kết quả GitHub Actions

Lượt CI tại commit `f597197` chạy thành công toàn bộ bước kiểm chứng trên runner Ubuntu. [Lượt CI](https://github.com/Hieeeeeeee/DevOps-Lab10/actions/runs/48345886027)

| Kiểm tra | Kết quả thực tế |
|---|---|
| Maven và JUnit | `BUILD SUCCESS`, 7/7 test qua, 0 lỗi |
| Compose và Jenkinsfile | Kiểm tra cấu hình và lint tĩnh qua |
| Docker | Image dựng thành công, container app Healthy |
| Newman qua app Docker | 9 request, 18 assertion, 0 lỗi |
| Prometheus | Target `student-manager` ở trạng thái up |
| Dọn runner | Compose hoàn thành down và xóa volume |

Lượt này kiểm chứng ứng dụng, API và Prometheus. Các tiêu chí Jenkins pipeline, Nexus, Docker Hub, ELK, Grafana, hoạt động nhóm và kiểm thử bảo mật vẫn cần bằng chứng riêng.
