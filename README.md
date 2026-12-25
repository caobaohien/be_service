# be_service

Backend Spring Boot 3 (Java 17, Gradle multi-module, PostgreSQL). **Một ứng dụng duy nhất, một cổng gRPC `9090`** phục vụ nhiều service:

| gRPC service | Module | Bảo vệ |
|---|---|---|
| `IdentityService` (register, login, refresh, logout) | `identity-service` | public |
| `OrderService` (get all, create, delete order) | `order-service` | **JWT** |
| `CatalogService` (categories, products, search) | `order-service` | **JWT** |

Không còn REST ở đây: client bên ngoài đi qua `../bff_gateway` (REST `:8080`), BFF gọi vào cổng gRPC `9090`.

## Cấu trúc

```
be_service
├── build.gradle / settings.gradle     # root = app Spring Boot duy nhất (BeServiceApplication)
├── common/                            # *.proto (identity, order, catalog) + JwtVerifier + JwtServerInterceptor
├── identity-service/                  # thư viện: user, refresh token, JWT RS256, Flyway (V1__identity.sql)
├── order-service/                     # thư viện: order/product/customer + gRPC adapters
├── keys/                              # GenKeys.java (khoá RS256 dev; *.pem đã được .gitignore)
└── src/main/resources/application*.properties   # cấu hình chung (DB, JWT, gRPC)
```

Thêm service mới = thêm module thư viện + 1 `@GrpcService` (gắn `interceptors = JwtServerInterceptor.class` nếu cần JWT).

## Yêu cầu
- JDK 17 (`JAVA_HOME` phải trỏ JDK 17), PostgreSQL `localhost:5432` (mặc định user `postgres` / `cbh123`, đổi bằng `DB_URL`, `DB_USERNAME`, `DB_PASSWORD`).
- Khoá JWT: `java keys/GenKeys.java keys` (JDK 17) tạo `keys/private.pem` + `keys/public.pem` (lần đầu).

## Chạy
```powershell
cd d:\CLT-Projects\be_service
.\gradlew.bat bootRun                  # gRPC :9090
.\gradlew.bat clean build              # build + test (test cần DB đang chạy)
```
Bảng `app_user`, `refresh_token` do Flyway tự tạo khi khởi động.

## Cấu hình chính (`application.properties`)
| Thuộc tính | Mặc định | Ý nghĩa |
|---|---|---|
| `GRPC_PORT` | `9090` | cổng gRPC dùng chung |
| `GRPC_ADDRESS` | `127.0.0.1` | chỉ nhận kết nối nội bộ; đặt `*` nếu BFF ở máy khác (nên bật TLS) |
| `JWT_PRIVATE_KEY_PATH` / `JWT_PUBLIC_KEY_PATH` | `keys/private.pem` / `keys/public.pem` | khoá ký / verify access token |
| `jwt.access-ttl` / `jwt.refresh-ttl` | `15m` / `30d` | thời hạn token |
