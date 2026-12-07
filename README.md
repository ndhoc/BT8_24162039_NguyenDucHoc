# BT8 – Quản lý sản phẩm và danh mục

Ứng dụng Spring Boot và Thymeleaf. Trang chủ sắp xếp sản phẩm theo giá tăng dần và lọc theo danh mục. Có CRUD qua REST/AJAX và GraphQL.

## Chạy nhanh

Cần Java 21 và Maven. Chạy lệnh dưới đây trong thư mục dự án.

```powershell
mvn spring-boot:run
```

Mở [http://localhost:8101](http://localhost:8101). H2 mặc định có 5 danh mục và 12 sản phẩm mẫu khi khởi tạo lần đầu.

## SQL Server

Tạo database `BT8` trong SSMS và chạy [script dữ liệu mẫu](database/bt8-sqlserver.sql). Script có 5 danh mục và 12 sản phẩm. Khôi phục ảnh bằng `& .\database\restore-demo-images.ps1`.

Đặt thông tin tài khoản SQL Server rồi chạy ứng dụng.

```powershell
$env:SQLSERVER_USER = '<tài khoản>'
$env:SQLSERVER_PASSWORD = '<mật khẩu>'
mvn spring-boot:run "-Dspring-boot.run.profiles=sqlserver"
```

Nếu dùng Windows Authentication với Java x64, tải DLL trước khi chạy.

```powershell
mvn dependency:copy "-Dartifact=com.microsoft.sqlserver:mssql-jdbc_auth:13.6.2.x64:dll" "-DoutputDirectory=target/sqlserver-auth"
$env:Path = "$(Resolve-Path 'target/sqlserver-auth');$env:Path"
$env:SQLSERVER_URL = 'jdbc:sqlserver://localhost:1433;databaseName=BT8;encrypt=true;trustServerCertificate=true;integratedSecurity=true'
mvn spring-boot:run "-Dspring-boot.run.profiles=sqlserver"
```

## Các trang demo

- **GraphQL** · [Sản phẩm](http://localhost:8101/graphql/products) · [Danh mục](http://localhost:8101/graphql/categories) · [GraphiQL](http://localhost:8101/graphiql)
- **REST/AJAX** · [Sản phẩm](http://localhost:8101/ajax/products) · [Danh mục](http://localhost:8101/ajax/categories) · [Swagger UI](http://localhost:8101/swagger-ui/index.html)

Chạy kiểm thử bằng `mvn test`.
