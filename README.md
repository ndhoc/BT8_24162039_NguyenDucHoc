# BT8 – JDBC SQL Server, Swagger 3, REST và GraphQL

BT8 kế thừa trang Thymeleaf, tìm kiếm, phân trang và quản lý nhiều ảnh cho sản phẩm từ BT7. Sản phẩm có thể gắn một danh mục. Các sản phẩm tạo trước đó hoặc chưa chọn danh mục vẫn sử dụng được.

## Chạy với SQL Server

Cần Java 21, Maven và SQL Server bật TCP/IP. Tạo database riêng bằng SSMS hoặc `sqlcmd` với tài khoản có quyền tạo database.

```sql
IF DB_ID(N'BT8') IS NULL
    CREATE DATABASE [BT8];
```

Với SQL Server Authentication, đặt biến môi trường trong PowerShell rồi chạy dự án.

```powershell
$env:SQLSERVER_URL = 'jdbc:sqlserver://localhost:1433;databaseName=BT8;encrypt=true;trustServerCertificate=true'
$env:SQLSERVER_USER = '<tài khoản SQL Server>'
$env:SQLSERVER_PASSWORD = '<mật khẩu>'
mvn spring-boot:run "-Dspring-boot.run.profiles=sqlserver"
```

Với Windows Authentication và Java x64, tải DLL đúng phiên bản driver và thêm thư mục chứa DLL vào `PATH` của phiên PowerShell.

```powershell
mvn dependency:copy "-Dartifact=com.microsoft.sqlserver:mssql-jdbc_auth:13.6.2.x64:dll" "-DoutputDirectory=target/sqlserver-auth"
$env:Path = "$(Resolve-Path 'target/sqlserver-auth');$env:Path"
$env:SQLSERVER_URL = 'jdbc:sqlserver://localhost:1433;databaseName=BT8;encrypt=true;trustServerCertificate=true;integratedSecurity=true'
mvn spring-boot:run "-Dspring-boot.run.profiles=sqlserver"
```

Hibernate tạo bảng `categories`, `products` và `product_images` khi khởi động với database trống. Tài khoản kết nối cần có quyền tạo hoặc cập nhật schema. Để chạy nhanh bằng H2 và 12 sản phẩm mẫu, dùng `mvn spring-boot:run` không kèm profile.

### Khôi phục dữ liệu mẫu từ GitHub

Tệp [bt8-sqlserver.sql](database/bt8-sqlserver.sql) tạo cấu trúc bảng và thêm 5 danh mục, 12 sản phẩm mẫu cùng dữ liệu ảnh. Tạo database trước, sau đó mở tệp trong SSMS và chạy ở database BT8, hoặc chạy lệnh sau trong PowerShell với Windows Authentication.

```powershell
sqlcmd -S lpc:localhost -E -C -d BT8 -b -f 65001 -i database/bt8-sqlserver.sql
& .\database\restore-demo-images.ps1
```

Script ảnh dùng tài nguyên có sẵn trong repo để khôi phục ảnh mẫu vào `uploads/products`. Nếu đổi thư mục upload, truyền `-Destination` tương ứng. Chạy lại hai script sẽ bỏ qua các danh mục, sản phẩm và tệp mẫu đã tồn tại. Database H2 `data/bt8.mv.db` và thư mục `uploads` là dữ liệu chạy cục bộ, đã được loại khỏi Git.

## Thử CRUD Category qua Swagger 3

- [Swagger UI](http://localhost:8101/swagger-ui/index.html) và [OpenAPI JSON](http://localhost:8101/v3/api-docs).
- [Trang quản lý sản phẩm](http://localhost:8101/products) có trường chọn danh mục trên form thêm và sửa sản phẩm.

| Phương thức | Đường dẫn | Đầu vào |
| --- | --- | --- |
| GET | `/api/category` | Xem danh sách |
| POST | `/api/category/getCategory` | Tham số `id` |
| POST | `/api/category/addCategory` | Form multipart có `categoryName` và `icon` tùy chọn |
| PUT | `/api/category/updateCategory` | Tham số `categoryId` và form multipart có `categoryName`, `icon` tùy chọn |
| DELETE | `/api/category/deleteCategory` | Tham số `categoryId` |

Tên danh mục được trả về trong `body.categoryName`. Nếu có ảnh, `body.icon` là tên tệp phục vụ tại `/uploads/products/{tên-tệp}`. Bỏ trống ảnh khi sửa để giữ ảnh cũ. API trả `409 Conflict` khi trùng tên hoặc khi danh mục cần xóa còn sản phẩm.

Chạy kiểm thử hồi quy với `mvn test`.

## Quản lý bằng AJAX trên Thymeleaf

- [Sản phẩm AJAX](http://localhost:8101/ajax/products) cho phép thêm, xem, sửa, xóa sản phẩm, gán danh mục, tải nhiều ảnh và tìm theo tên có phân trang.
- [Danh mục AJAX](http://localhost:8101/ajax/categories) cho phép thêm, xem, sửa, xóa danh mục và tải ảnh đại diện.

Hai trang dùng Fetch để gọi REST API cùng máy chủ. Khi lưu hoặc xóa, danh sách cập nhật ngay trên trang. CRUD danh mục dùng các đầu API ở bảng trên.

| Phương thức | Đường dẫn Product | Đầu vào |
| --- | --- | --- |
| GET | `/api/product` | `keyword` tùy chọn, `page` bắt đầu từ 0 và `size` mặc định 10 |
| GET | `/api/product/{id}` | ID sản phẩm |
| POST | `/api/product` | Form multipart |
| PUT | `/api/product/{id}` | Form multipart và ID sản phẩm |
| DELETE | `/api/product/{id}` | ID sản phẩm |

Form multipart của Product yêu cầu `name`, `price` và `quantity`. Các trường tùy chọn gồm `description`, `categoryId` và một hoặc nhiều phần tệp cùng tên `imageFiles`. Bỏ trống danh mục để lưu sản phẩm chưa phân loại. Khi sửa, ảnh mới được thêm vào bộ ảnh hiện có. API trả `price` dưới dạng chuỗi thập phân để giữ nguyên độ chính xác. Danh sách sản phẩm nằm trong `body.items`.

## GraphQL và AJAX trên Thymeleaf

- [Trang chủ](http://localhost:8101/) gọi `productsByPrice` để hiển thị toàn bộ sản phẩm từ giá thấp đến cao. Chọn danh mục sẽ gọi `productsByCategory(categoryId)` và giữ thứ tự theo giá.
- [Sản phẩm GraphQL](http://localhost:8101/graphql/products) và [Danh mục GraphQL](http://localhost:8101/graphql/categories) có thêm, xem, sửa, xóa, tìm theo tên và phân trang.
- Gửi query và mutation tới `POST /graphql`, hoặc mở [GraphiQL](http://localhost:8101/graphiql). Schema nằm tại [catalog.graphqls](src/main/resources/graphql/catalog.graphqls).

`products` và `categories` nhận `keyword`, `page` bắt đầu từ 0 và `size` từ 1 đến 100. Kết quả gồm `items`, `page`, `size`, `totalPages` và `totalItems`. Giá nhập và xuất GraphQL dùng chuỗi thập phân, ví dụ `"1290000.00"`. Mở các trang REST/AJAX để tải hoặc thay ảnh. Khi sửa thông tin qua GraphQL, ảnh hiện có được giữ lại.

```graphql
query {
  productsByPrice {
    id
    name
    price
    categoryId
  }
  categories(keyword: "Thiết bị", page: 0, size: 5) {
    totalItems
    items { categoryId categoryName }
  }
}
```
