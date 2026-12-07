-- Run in the database selected for BT8. Contains sample data only.
SET NOCOUNT ON;
SET XACT_ABORT ON;

BEGIN TRANSACTION;

IF OBJECT_ID(N'dbo.categories', N'U') IS NULL
    CREATE TABLE dbo.categories (
        category_id BIGINT IDENTITY(1,1) PRIMARY KEY,
        category_name NVARCHAR(200) NOT NULL UNIQUE,
        icon VARCHAR(64) NULL,
        version BIGINT NOT NULL
    );

IF OBJECT_ID(N'dbo.products', N'U') IS NULL
    CREATE TABLE dbo.products (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        created_at DATETIME2(6) NOT NULL,
        description NVARCHAR(1000) NULL,
        name NVARCHAR(200) NOT NULL,
        price DECIMAL(18,2) NOT NULL,
        quantity INT NOT NULL,
        category_id BIGINT NULL REFERENCES dbo.categories(category_id)
    );

IF OBJECT_ID(N'dbo.product_images', N'U') IS NULL
    CREATE TABLE dbo.product_images (
        id BIGINT IDENTITY(1,1) PRIMARY KEY,
        created_at DATETIME2(6) NOT NULL,
        display_order INT NOT NULL,
        image_url VARCHAR(500) NOT NULL,
        is_primary BIT NOT NULL,
        product_id BIGINT NOT NULL REFERENCES dbo.products(id)
    );

INSERT INTO dbo.categories (category_name, icon, version)
SELECT demo.category_name, demo.icon, 0
FROM (VALUES
    (N'Máy tính và màn hình',        '26f83513-63b1-4485-8f00-000000000101.png'),
    (N'Điện thoại và máy tính bảng', '26f83513-63b1-4485-8f00-000000000102.png'),
    (N'Phụ kiện máy tính',           '26f83513-63b1-4485-8f00-000000000103.png'),
    (N'Âm thanh',                    '26f83513-63b1-4485-8f00-000000000104.png'),
    (N'Thiết bị lưu trữ',            '26f83513-63b1-4485-8f00-000000000105.png')
) AS demo(category_name, icon)
WHERE NOT EXISTS (
    SELECT 1
    FROM dbo.categories AS existing
    WHERE existing.category_name = demo.category_name
);

DECLARE @AddedProducts TABLE (id BIGINT PRIMARY KEY, name NVARCHAR(200) NOT NULL);

INSERT INTO dbo.products (created_at, description, name, price, quantity, category_id)
OUTPUT inserted.id, inserted.name INTO @AddedProducts (id, name)
SELECT SYSDATETIME(), demo.description, demo.name, demo.price, demo.quantity, category.category_id
FROM (VALUES
    (N'Laptop Dell Inspiron', N'Máy tính xách tay phục vụ học tập và làm việc.', 18500000.00, 10, N'Máy tính và màn hình'),
    (N'Chuột Logitech M185', N'Chuột không dây nhỏ gọn.', 289000.00, 50, N'Phụ kiện máy tính'),
    (N'Bàn phím cơ AKKO', N'Bàn phím cơ với đèn nền RGB.', 1290000.00, 25, N'Phụ kiện máy tính'),
    (N'Màn hình LG 24 inch', N'Màn hình Full HD cho góc làm việc.', 3290000.00, 12, N'Máy tính và màn hình'),
    (N'Tai nghe Sony', N'Tai nghe chụp tai cho học tập và giải trí.', 890000.00, 30, N'Âm thanh'),
    (N'Ổ cứng SSD 1TB', N'Lưu trữ tốc độ cao.', 1690000.00, 18, N'Thiết bị lưu trữ'),
    (N'Webcam Full HD', N'Hình ảnh rõ nét cho cuộc họp trực tuyến.', 650000.00, 22, N'Phụ kiện máy tính'),
    (N'Giá đỡ laptop', N'Giá đỡ điều chỉnh độ cao.', 390000.00, 35, N'Phụ kiện máy tính'),
    (N'Điện thoại thông minh', N'Điện thoại màn hình lớn cho công việc và giải trí.', 9990000.00, 16, N'Điện thoại và máy tính bảng'),
    (N'Máy tính bảng', N'Máy tính bảng mỏng nhẹ, phù hợp học tập và làm việc.', 6490000.00, 14, N'Điện thoại và máy tính bảng'),
    (N'Loa Bluetooth', N'Loa di động kết nối không dây.', 1290000.00, 28, N'Âm thanh'),
    (N'Máy ảnh kỹ thuật số', N'Máy ảnh nhỏ gọn để lưu giữ khoảnh khắc.', 12500000.00, 8, NULL)
) AS demo(name, description, price, quantity, category_name)
LEFT JOIN dbo.categories AS category ON category.category_name = demo.category_name
WHERE NOT EXISTS (
    SELECT 1
    FROM dbo.products AS existing
    WHERE existing.name = demo.name
);

INSERT INTO dbo.product_images (created_at, display_order, image_url, is_primary, product_id)
SELECT SYSDATETIME(), demo.display_order, demo.image_url,
       CASE WHEN demo.display_order = 0 THEN 1 ELSE 0 END, product.id
FROM (VALUES
    (N'Laptop Dell Inspiron',    0, '26f83513-63b1-4485-8f00-000000000005.png'),
    (N'Laptop Dell Inspiron',    1, '26f83513-63b1-4485-8f00-000000000013.png'),
    (N'Chuột Logitech M185',     0, '26f83513-63b1-4485-8f00-000000000006.png'),
    (N'Bàn phím cơ AKKO',        0, '26f83513-63b1-4485-8f00-000000000007.png'),
    (N'Bàn phím cơ AKKO',        1, '26f83513-63b1-4485-8f00-000000000014.png'),
    (N'Màn hình LG 24 inch',     0, '26f83513-63b1-4485-8f00-000000000008.png'),
    (N'Tai nghe Sony',           0, '26f83513-63b1-4485-8f00-000000000009.png'),
    (N'Ổ cứng SSD 1TB',          0, '26f83513-63b1-4485-8f00-000000000010.png'),
    (N'Webcam Full HD',          0, '26f83513-63b1-4485-8f00-000000000011.png'),
    (N'Giá đỡ laptop',           0, '26f83513-63b1-4485-8f00-000000000012.png'),
    (N'Điện thoại thông minh',   0, '26f83513-63b1-4485-8f00-000000000001.png'),
    (N'Điện thoại thông minh',   1, '26f83513-63b1-4485-8f00-000000000015.png'),
    (N'Máy tính bảng',           0, '26f83513-63b1-4485-8f00-000000000002.png'),
    (N'Loa Bluetooth',           0, '26f83513-63b1-4485-8f00-000000000003.png'),
    (N'Máy ảnh kỹ thuật số',     0, '26f83513-63b1-4485-8f00-000000000004.png')
) AS demo(product_name, display_order, image_url)
JOIN @AddedProducts AS product ON product.name = demo.product_name;

COMMIT TRANSACTION;
