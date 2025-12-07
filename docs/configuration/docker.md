# Docker Compose Guide - Hướng Dẫn Sử Dụng

## 📋 Tổng Quan

File `docker-compose.yml` đã được cập nhật với các cải tiến:

✅ **Phiên bản cụ thể** cho tất cả images
✅ **Kafka KRaft mode** - không cần Zookeeper
✅ **Kafka UI** - giao diện quản lý Kafka
✅ **Health checks** cho tất cả services
✅ **Restart policies** tự động khởi động lại
✅ **Persistent volumes** cho dữ liệu

## 🐳 Các Services

### 1. SQL Server
- **Image:** `mcr.microsoft.com/mssql/server:2022-CU10-ubuntu-22.04`
- **Port:** 1433
- **Username:** sa
- **Password:** YourPassword123
- **Volume:** sqlserver_data

### 2. Kafka (KRaft Mode)
- **Image:** `confluentinc/cp-kafka:7.6.0`
- **Ports:** 
  - 9092 (Client connections)
  - 9093 (Controller)
- **Volume:** kafka_data
- **Đặc điểm:** Không cần Zookeeper, sử dụng KRaft mode mới

### 3. Kafka UI
- **Image:** `provectuslabs/kafka-ui:v0.7.2`
- **Port:** 8090
- **URL:** http://localhost:8090
- **Tính năng:**
  - Xem topics, messages
  - Tạo/xóa topics
  - Monitor consumers
  - Quản lý brokers

### 4. Eureka Server
- **Image:** `steeltoeoss/eureka-server:3.2.0`
- **Port:** 8761
- **URL:** http://localhost:8761

## 🚀 Cách Sử Dụng

### Khởi Động Tất Cả Services

```bash
docker-compose up -d
```

### Xem Logs

```bash
# Tất cả services
docker-compose logs -f

# Một service cụ thể
docker-compose logs -f kafka
docker-compose logs -f sqlserver
docker-compose logs -f kafka-ui
```

### Kiểm Tra Trạng Thái

```bash
docker-compose ps
```

### Dừng Services

```bash
# Dừng nhưng giữ data
docker-compose stop

# Dừng và xóa containers (giữ volumes)
docker-compose down

# Dừng và xóa tất cả (bao gồm volumes)
docker-compose down -v
```

### Khởi Động Lại

```bash
# Khởi động lại tất cả
docker-compose restart

# Khởi động lại một service
docker-compose restart kafka
```

## 🔍 Kiểm Tra Services

### SQL Server

**Sử dụng Docker:**
```bash
docker exec -it sqlserver /opt/mssql-tools/bin/sqlcmd -S localhost -U sa -P YourPassword123
```

**Sử dụng Azure Data Studio hoặc SSMS:**
- Server: localhost,1433
- Username: sa
- Password: YourPassword123

### Kafka

**Kiểm tra Kafka đang chạy:**
```bash
docker exec -it kafka kafka-broker-api-versions --bootstrap-server localhost:9092
```

**Tạo topic:**
```bash
docker exec -it kafka kafka-topics --create --topic test-topic --bootstrap-server localhost:9092 --partitions 3 --replication-factor 1
```

**List topics:**
```bash
docker exec -it kafka kafka-topics --list --bootstrap-server localhost:9092
```

**Gửi message:**
```bash
docker exec -it kafka kafka-console-producer --topic test-topic --bootstrap-server localhost:9092
```

**Nhận message:**
```bash
docker exec -it kafka kafka-console-consumer --topic test-topic --from-beginning --bootstrap-server localhost:9092
```

### Kafka UI

Mở trình duyệt: **http://localhost:8090**

Bạn có thể:
- Xem danh sách topics
- Tạo/xóa topics
- Gửi/nhận messages
- Monitor consumers
- Xem broker information

### Eureka Server

Mở trình duyệt: **http://localhost:8761**

## 📊 Health Checks

Tất cả services đều có health checks:

```bash
# Kiểm tra health status
docker inspect --format='{{.State.Health.Status}}' sqlserver
docker inspect --format='{{.State.Health.Status}}' kafka
docker inspect --format='{{.State.Health.Status}}' eureka-server
```

Status có thể là:
- `starting` - Đang khởi động
- `healthy` - Khỏe mạnh
- `unhealthy` - Có vấn đề

## 🔧 Cấu Hình Nâng Cao

### Thay Đổi Password SQL Server

Sửa trong `docker-compose.yml`:
```yaml
environment:
  - SA_PASSWORD=YourNewPassword123!
```

Và trong healthcheck:
```yaml
healthcheck:
  test: /opt/mssql-tools/bin/sqlcmd -S localhost -U sa -P YourNewPassword123! -Q "SELECT 1" || exit 1
```

### Thay Đổi Port

```yaml
ports:
  - "1434:1433"  # SQL Server
  - "9093:9092"  # Kafka
  - "8091:8080"  # Kafka UI
  - "8762:8761"  # Eureka
```

### Tăng Memory cho Kafka

```yaml
kafka:
  environment:
    KAFKA_HEAP_OPTS: "-Xmx1G -Xms1G"
```

## 🗄️ Quản Lý Volumes

### Xem Volumes

```bash
docker volume ls
```

### Backup Volume

```bash
# SQL Server
docker run --rm -v services_v2_sqlserver_data:/data -v $(pwd):/backup ubuntu tar czf /backup/sqlserver-backup.tar.gz /data

# Kafka
docker run --rm -v services_v2_kafka_data:/data -v $(pwd):/backup ubuntu tar czf /backup/kafka-backup.tar.gz /data
```

### Restore Volume

```bash
docker run --rm -v services_v2_sqlserver_data:/data -v $(pwd):/backup ubuntu tar xzf /backup/sqlserver-backup.tar.gz -C /
```

### Xóa Volumes

```bash
# Xóa tất cả volumes (cẩn thận!)
docker-compose down -v

# Xóa volume cụ thể
docker volume rm services_v2_sqlserver_data
docker volume rm services_v2_kafka_data
```

## 🐛 Troubleshooting

### Lỗi: Port đã được sử dụng

```
Error: Bind for 0.0.0.0:1433 failed: port is already allocated
```

**Giải pháp:**
1. Kiểm tra process đang dùng port:
```bash
# Windows
netstat -ano | findstr :1433

# Linux/Mac
lsof -i :1433
```

2. Dừng process hoặc thay đổi port trong docker-compose.yml

### Lỗi: Kafka không khởi động

```bash
# Xem logs
docker-compose logs kafka

# Xóa data và khởi động lại
docker-compose down -v
docker-compose up -d
```

### Lỗi: SQL Server không kết nối được

**Kiểm tra:**
1. Container đang chạy:
```bash
docker ps | grep sqlserver
```

2. Health check:
```bash
docker inspect --format='{{.State.Health.Status}}' sqlserver
```

3. Logs:
```bash
docker-compose logs sqlserver
```

### Lỗi: Kafka UI không kết nối Kafka

**Giải pháp:**
1. Đợi Kafka healthy:
```bash
docker inspect --format='{{.State.Health.Status}}' kafka
```

2. Restart Kafka UI:
```bash
docker-compose restart kafka-ui
```

## 📈 Monitoring

### Xem Resource Usage

```bash
docker stats
```

### Xem Disk Usage

```bash
docker system df
```

## 🔐 Security Best Practices

> [!CAUTION]
> **QUAN TRỌNG:** Đây là cấu hình cho development. Không sử dụng cho production!

### Cho Production:

1. **Thay đổi passwords:**
```yaml
environment:
  - SA_PASSWORD=${DB_PASSWORD}  # Từ .env
```

2. **Sử dụng secrets:**
```yaml
secrets:
  db_password:
    file: ./secrets/db_password.txt
```

3. **Giới hạn network:**
```yaml
networks:
  services-network:
    driver: bridge
    internal: true  # Không expose ra ngoài
```

4. **Sử dụng TLS/SSL**

## 📝 Các Lệnh Hữu Ích

```bash
# Rebuild images
docker-compose build

# Pull latest images
docker-compose pull

# Xem cấu hình
docker-compose config

# Validate file
docker-compose config --quiet

# Scale service (nếu hỗ trợ)
docker-compose up -d --scale kafka=3

# Remove stopped containers
docker-compose rm

# Pause/Unpause
docker-compose pause
docker-compose unpause
```

## 🎯 Quick Start Checklist

- [ ] Cài đặt Docker Desktop
- [ ] Clone/tạo project
- [ ] Tạo file `.env` (nếu cần)
- [ ] Chạy `docker-compose up -d`
- [ ] Đợi health checks pass
- [ ] Kiểm tra Kafka UI: http://localhost:8090
- [ ] Kiểm tra Eureka: http://localhost:8761
- [ ] Test kết nối SQL Server
- [ ] Chạy ứng dụng Spring Boot

## 📚 Tài Liệu Tham Khảo

- [Docker Compose Documentation](https://docs.docker.com/compose/)
- [Kafka KRaft Mode](https://kafka.apache.org/documentation/#kraft)
- [Kafka UI Documentation](https://docs.kafka-ui.provectus.io/)
- [SQL Server on Docker](https://learn.microsoft.com/en-us/sql/linux/quickstart-install-connect-docker)

## 💡 Tips

1. **Sử dụng Docker Desktop Dashboard** để quản lý containers trực quan

2. **Tạo alias cho các lệnh thường dùng:**
```bash
# Windows PowerShell
function dcu { docker-compose up -d }
function dcd { docker-compose down }
function dcl { docker-compose logs -f $args }
```

3. **Sử dụng .env file cho docker-compose:**
```yaml
environment:
  - SA_PASSWORD=${DB_PASSWORD:-YourPassword123}
```

4. **Backup thường xuyên** trước khi chạy `docker-compose down -v`

## ✨ Tóm Tắt Phiên Bản

| Service | Image | Version | Port |
|---------|-------|---------|------|
| SQL Server | mcr.microsoft.com/mssql/server | 2022-CU10 | 1433 |
| Kafka | confluentinc/cp-kafka | 7.6.0 | 9092 |
| Kafka UI | provectuslabs/kafka-ui | v0.7.2 | 8090 |
| Eureka | steeltoeoss/eureka-server | 3.2.0 | 8761 |

**Lưu ý:** Kafka 7.6.0 sử dụng KRaft mode, không cần Zookeeper!
