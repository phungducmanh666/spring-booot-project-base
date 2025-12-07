# Hướng Dẫn Sử Dụng Biến Môi Trường (.env)

## 📝 Tổng Quan

Project này sử dụng file `.env` để quản lý các biến môi trường trong quá trình phát triển. Điều này giúp:
- Tách biệt cấu hình khỏi code
- Dễ dàng thay đổi cấu hình mà không cần sửa code
- Bảo mật thông tin nhạy cảm (password, API keys)
- Dễ dàng chuyển đổi giữa các môi trường (dev, staging, production)

## 🚀 Cách Sử Dụng

### Bước 1: Tạo File .env

Copy file `.env.example` thành `.env`:

**Windows (PowerShell):**
```powershell
Copy-Item .env.example .env
```

**Windows (CMD):**
```cmd
copy .env.example .env
```

**Linux/Mac:**
```bash
cp .env.example .env
```

### Bước 2: Cấu Hình Biến Môi Trường

Mở file `.env` và cập nhật các giá trị theo môi trường của bạn:

```env
# Database Configuration
DB_HOST=localhost
DB_PORT=1433
DB_NAME=datn_db
DB_USERNAME=sa
DB_PASSWORD=YourStrongPassword123!

# Kafka Configuration
KAFKA_BOOTSTRAP_SERVERS=localhost:9092
KAFKA_CONSUMER_GROUP_ID=services-v2-group

# Eureka Configuration
EUREKA_SERVER_URL=http://localhost:8761/eureka/

# Application Configuration
SERVER_PORT=8080
APP_NAME=services-v2

# Logging Level
LOG_LEVEL_ROOT=INFO
LOG_LEVEL_APP=DEBUG
```

### Bước 3: Chạy Ứng Dụng

Chạy ứng dụng như bình thường:

```bash
mvn spring-boot:run
```

Hoặc:

```bash
mvn clean package
java -jar target/services-v2-1.0.0.jar
```

## 🔧 Các Biến Môi Trường

### Database (SQL Server)

| Biến | Mô Tả | Giá Trị Mặc Định |
|------|-------|------------------|
| `DB_HOST` | Địa chỉ server database | `localhost` |
| `DB_PORT` | Port của SQL Server | `1433` |
| `DB_NAME` | Tên database | `datn_db` |
| `DB_USERNAME` | Username để kết nối | `sa` |
| `DB_PASSWORD` | Password để kết nối | `YourPassword123` |

**Ví dụ kết nối:**
```env
# Local development
DB_HOST=localhost
DB_PORT=1433
DB_NAME=datn_db
DB_USERNAME=sa
DB_PASSWORD=MyPassword123

# Remote server
DB_HOST=192.168.1.100
DB_PORT=1433
DB_NAME=production_db
DB_USERNAME=app_user
DB_PASSWORD=SecurePassword456!
```

### Kafka

| Biến | Mô Tả | Giá Trị Mặc Định |
|------|-------|------------------|
| `KAFKA_BOOTSTRAP_SERVERS` | Địa chỉ Kafka broker | `localhost:9092` |
| `KAFKA_CONSUMER_GROUP_ID` | Consumer group ID | `services-v2-group` |

**Ví dụ:**
```env
# Single broker
KAFKA_BOOTSTRAP_SERVERS=localhost:9092

# Multiple brokers
KAFKA_BOOTSTRAP_SERVERS=kafka1:9092,kafka2:9092,kafka3:9092
```

### Eureka Discovery

| Biến | Mô Tả | Giá Trị Mặc Định |
|------|-------|------------------|
| `EUREKA_SERVER_URL` | URL của Eureka Server | `http://localhost:8761/eureka/` |

### Application

| Biến | Mô Tả | Giá Trị Mặc Định |
|------|-------|------------------|
| `SERVER_PORT` | Port ứng dụng chạy | `8080` |
| `APP_NAME` | Tên ứng dụng | `services-v2` |

### Logging

| Biến | Mô Tả | Giá Trị Mặc Định |
|------|-------|------------------|
| `LOG_LEVEL_ROOT` | Log level chung | `INFO` |
| `LOG_LEVEL_APP` | Log level cho package com.datn | `DEBUG` |

**Các mức log:** `TRACE`, `DEBUG`, `INFO`, `WARN`, `ERROR`

## 🔒 Bảo Mật

> [!CAUTION]
> **QUAN TRỌNG:** File `.env` chứa thông tin nhạy cảm và đã được thêm vào `.gitignore`

### ✅ Nên Làm:
- ✅ Sử dụng `.env` cho development local
- ✅ Sử dụng `.env.example` làm template (không chứa giá trị thật)
- ✅ Commit file `.env.example` vào Git
- ✅ Sử dụng password mạnh
- ✅ Thay đổi password mặc định

### ❌ Không Nên:
- ❌ **KHÔNG BAO GIỜ** commit file `.env` vào Git
- ❌ Không chia sẻ file `.env` qua email/chat
- ❌ Không sử dụng password đơn giản
- ❌ Không để file `.env` trong thư mục public

## 🌍 Môi Trường Khác Nhau

### Development (Local)
```env
DB_HOST=localhost
DB_PORT=1433
DB_NAME=datn_dev
LOG_LEVEL_APP=DEBUG
```

### Staging
```env
DB_HOST=staging-db.example.com
DB_PORT=1433
DB_NAME=datn_staging
LOG_LEVEL_APP=INFO
```

### Production
```env
DB_HOST=prod-db.example.com
DB_PORT=1433
DB_NAME=datn_production
LOG_LEVEL_ROOT=WARN
LOG_LEVEL_APP=INFO
```

## 🐳 Sử Dụng với Docker

Khi chạy với Docker, bạn có thể:

### Option 1: Sử dụng file .env
```bash
docker run --env-file .env -p 8080:8080 services-v2
```

### Option 2: Truyền biến trực tiếp
```bash
docker run \
  -e DB_HOST=localhost \
  -e DB_PORT=1433 \
  -e DB_NAME=datn_db \
  -p 8080:8080 \
  services-v2
```

### Option 3: Docker Compose
```yaml
version: '3.8'
services:
  app:
    image: services-v2
    env_file:
      - .env
    ports:
      - "8080:8080"
```

## 🔍 Kiểm Tra Cấu Hình

Khi ứng dụng khởi động, bạn sẽ thấy log:

```
INFO  c.d.s.config.DotenvConfig - Environment variables loaded successfully from .env file
```

Nếu file `.env` không tồn tại:
```
WARN  c.d.s.config.DotenvConfig - Could not load .env file: ... Using default values or system environment variables.
```

## 📚 Thêm Biến Mới

### Bước 1: Thêm vào .env.example
```env
# New Feature Configuration
NEW_FEATURE_API_KEY=your_api_key_here
NEW_FEATURE_ENABLED=true
```

### Bước 2: Thêm vào .env (của bạn)
```env
NEW_FEATURE_API_KEY=actual_api_key_value
NEW_FEATURE_ENABLED=true
```

### Bước 3: Sử dụng trong application.yml
```yaml
new-feature:
  api-key: ${NEW_FEATURE_API_KEY:default_value}
  enabled: ${NEW_FEATURE_ENABLED:false}
```

### Bước 4: Sử dụng trong Java code
```java
@Value("${new-feature.api-key}")
private String apiKey;

@Value("${new-feature.enabled}")
private boolean enabled;
```

## 🆘 Troubleshooting

### Lỗi: Không kết nối được database
```
Caused by: java.sql.SQLException: Cannot open database
```

**Giải pháp:**
1. Kiểm tra file `.env` có tồn tại không
2. Kiểm tra các giá trị `DB_HOST`, `DB_PORT`, `DB_NAME`
3. Kiểm tra SQL Server đã chạy chưa
4. Kiểm tra username/password đúng chưa

### Lỗi: Biến môi trường không được load
```
Using default values...
```

**Giải pháp:**
1. Đảm bảo file `.env` ở thư mục gốc project
2. Restart ứng dụng
3. Kiểm tra format file `.env` (không có dấu ngoặc kép không cần thiết)

### Lỗi: Port đã được sử dụng
```
Port 8080 was already in use
```

**Giải pháp:**
Thay đổi port trong `.env`:
```env
SERVER_PORT=8081
```

## 💡 Tips

1. **Sử dụng comment trong .env:**
```env
# Database cho môi trường development
DB_HOST=localhost
DB_PORT=1433
```

2. **Không cần dấu ngoặc kép:**
```env
# Đúng
DB_PASSWORD=MyPassword123

# Không cần thiết
DB_PASSWORD="MyPassword123"
```

3. **Backup file .env:**
```bash
# Tạo backup
copy .env .env.backup

# Restore từ backup
copy .env.backup .env
```

4. **Kiểm tra biến đã load:**
Thêm log trong code để kiểm tra:
```java
log.info("Database Host: {}", environment.getProperty("DB_HOST"));
```

## 📖 Tài Liệu Tham Khảo

- [Spring Boot Externalized Configuration](https://docs.spring.io/spring-boot/docs/current/reference/html/features.html#features.external-config)
- [Dotenv Java Library](https://github.com/cdimascio/dotenv-java)
- [12 Factor App - Config](https://12factor.net/config)
