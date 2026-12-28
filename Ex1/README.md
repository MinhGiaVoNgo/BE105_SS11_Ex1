# Bài tập khá 1 (SS11): Caching danh mục thuốc (Redis Cache)

## Nội dung chính
- Cấu hình Redis làm Cache Provider trong `application.properties` (`spring.cache.type=redis`, `spring.data.redis.host=localhost`, `spring.data.redis.port=6379`).
- Cấu hình `RedisCacheConfig` lưu trữ dữ liệu thuốc dưới dạng JSON (`GenericJackson2JsonRedisSerializer`) để tối ưu bộ nhớ và dễ quan sát trong Redis.
- Sử dụng `@Cacheable(value = "medicines", key = "#id")` tại phương thức `MedicineService.getMedicineById(Long id)` theo mẫu **Cache-aside pattern**.
- Bật `spring.jpa.show-sql=true` và log thời gian thực thi (ms) để so sánh trực tiếp giữa lần gọi đầu tiên (truy vấn DB) và các lần gọi sau (đọc từ Redis Cache < 10ms).

## Cách chạy và kiểm tra
1. Khởi động Redis và PostgreSQL bằng Docker Compose:
   ```bash
   docker compose up -d
   ```
   *(Nếu đã có PostgreSQL cục bộ, chạy `init-db.sql` để tạo database `pharmacy_cache_db` và đảm bảo Redis đang chạy ở cổng `6379`.)*

2. Khởi động ứng dụng Spring Boot (`medicine-cache-service`, port `8081`):
   ```bash
   cd medicine-cache-service
   mvn spring-boot:run
   ```
   Khi khởi động, `DataInitializer` tự động nạp sẵn 5 loại thuốc mẫu (ID từ `1` đến `5`).

3. Kiểm tra cơ chế Cache-aside:
   - **Lần 1** gọi API lấy chi tiết thuốc ID = 1:
     ```bash
     curl -i http://localhost:8081/api/v1/medicines/1
     ```
     Quan sát console: xuất hiện log `Cache MISS` và câu lệnh SQL `select ... from medicines where id=?`.
   - **Lần 2** gọi lại cùng API:
     ```bash
     curl -i http://localhost:8081/api/v1/medicines/1
     ```
     Quan sát console: **không có câu lệnh SQL**, header `X-Response-Time-Ms` < 10ms.
   - Kiểm tra dữ liệu đã lưu trong Redis:
     ```bash
     docker exec -it ss11-ex1-redis redis-cli KEYS "*"
     docker exec -it ss11-ex1-redis redis-cli GET "medicines::1"
     ```
