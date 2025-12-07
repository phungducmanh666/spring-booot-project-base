# Environment Variable Testing Guide

## Tổng quan

Test suite này đảm bảo rằng ứng dụng có thể đọc đúng các biến môi trường từ file `.env` bằng cách sử dụng thư viện `dotenv-java`.

## Test Classes

### 1. EnvironmentVariableLoadingTest ✅ (Recommended)

**File:** `src/test/java/com/datn/servicesv2/config/EnvironmentVariableLoadingTest.java`

**Mô tả:** Test đơn giản, nhanh, không cần Spring context. Kiểm tra trực tiếp việc đọc file `.env`.

**Test Cases:**
- ✓ Should successfully load .env file
- ✓ Should load database configuration variables
- ✓ Should load Kafka configuration variables
- ✓ Should load Eureka configuration variable
- ✓ Should load application configuration variables
- ✓ Should validate variable formats
- ✓ Should have all required variables present
- ✓ Should demonstrate environment variable usage

**Chạy test:**
```bash
mvn test -Dtest=EnvironmentVariableLoadingTest
```

**Kết quả mẫu:**
```
=== Database Configuration ===
DB_HOST: localhost
DB_PORT: 1433
DB_NAME: datn_db
DB_USERNAME: sa
DB_PASSWORD: ***HIDDEN***
✓ All database variables loaded successfully

=== Kafka Configuration ===
KAFKA_BOOTSTRAP_SERVERS: localhost:9092
KAFKA_CONSUMER_GROUP_ID: services-v2-group
✓ All Kafka variables loaded successfully

=== Required Variables Check ===
✓ DB_HOST is present
✓ DB_PORT is present
✓ DB_NAME is present
...
Summary: 12 found, 0 missing

Tests run: 8, Failures: 0, Errors: 0, Skipped: 0
```

### 2. EnvironmentVariableTest

**File:** `src/test/java/com/datn/servicesv2/config/EnvironmentVariableTest.java`

**Mô tả:** Test tích hợp với Spring context. Kiểm tra cả việc đọc `.env` và tích hợp với Spring Boot.

**Lưu ý:** Test này yêu cầu Spring context khởi động hoàn chỉnh, có thể gặp lỗi nếu thiếu cấu hình database hoặc các service khác.

## Cấu trúc File .env

File `.env` nên chứa các biến sau (tham khảo `.env.example`):

```env
# Database Configuration
DB_HOST=localhost
DB_PORT=1433
DB_NAME=datn_db
DB_USERNAME=sa
DB_PASSWORD=YourPassword123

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

## Cách sử dụng trong code

### 1. Sử dụng Dotenv trực tiếp

```java
import io.github.cdimascio.dotenv.Dotenv;

public class Example {
    public static void main(String[] args) {
        Dotenv dotenv = Dotenv.configure()
                .ignoreIfMissing()
                .load();
        
        String dbHost = dotenv.get("DB_HOST", "localhost");
        String dbPort = dotenv.get("DB_PORT", "1433");
        
        System.out.println("DB Host: " + dbHost);
    }
}
```

### 2. Sử dụng với Spring Boot

Spring Boot tự động đọc biến môi trường thông qua `application.yml`:

```yaml
spring:
  datasource:
    url: jdbc:sqlserver://${DB_HOST:localhost}:${DB_PORT:1433}
    username: ${DB_USERNAME:sa}
    password: ${DB_PASSWORD:password}
```

Trong code:

```java
@Value("${DB_HOST}")
private String dbHost;

@Value("${DB_PORT}")
private String dbPort;
```

## Chạy tất cả tests

```bash
# Chạy tất cả tests
mvn test

# Chạy chỉ environment variable tests
mvn test -Dtest=EnvironmentVariable*

# Chạy với output chi tiết
mvn test -Dtest=EnvironmentVariableLoadingTest -X
```

## Troubleshooting

### Lỗi: File .env không tìm thấy

**Giải pháp:**
1. Đảm bảo file `.env` nằm ở thư mục root của project
2. Copy từ `.env.example`: `cp .env.example .env`
3. Cập nhật các giá trị trong `.env` theo môi trường của bạn

### Lỗi: Biến môi trường không được load

**Giải pháp:**
1. Kiểm tra format của file `.env` (không có khoảng trắng thừa)
2. Đảm bảo dependency `dotenv-java` đã được thêm vào `pom.xml`
3. Restart IDE nếu cần

### Lỗi: Spring context không khởi động

**Giải pháp:**
1. Sử dụng `EnvironmentVariableLoadingTest` thay vì `EnvironmentVariableTest`
2. Kiểm tra cấu hình database
3. Đảm bảo các service phụ thuộc (Kafka, Eureka) đang chạy hoặc sử dụng profile test

## Best Practices

1. **Không commit file .env** - File này chứa thông tin nhạy cảm
2. **Sử dụng .env.example** - Cung cấp template cho team
3. **Validate format** - Luôn kiểm tra format của biến (port phải là số, URL phải có http://)
4. **Default values** - Luôn cung cấp giá trị mặc định cho development
5. **Document variables** - Ghi chú rõ ràng mục đích của từng biến

## Tích hợp CI/CD

Trong CI/CD pipeline, bạn có thể:

1. **Tạo .env từ secrets:**
```bash
echo "DB_HOST=${{ secrets.DB_HOST }}" >> .env
echo "DB_PORT=${{ secrets.DB_PORT }}" >> .env
# ...
```

2. **Hoặc sử dụng environment variables trực tiếp:**
```bash
export DB_HOST=localhost
export DB_PORT=1433
mvn test
```

## Kết luận

Test suite này đảm bảo:
- ✅ File `.env` được đọc thành công
- ✅ Tất cả biến cần thiết đều có mặt
- ✅ Format của các biến đúng chuẩn
- ✅ Tích hợp tốt với Spring Boot
- ✅ Dễ dàng debug và troubleshoot
