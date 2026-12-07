package com.nguyenduchoc.bt8.config;

import java.io.IOException;
import java.io.InputStream;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.core.io.ClassPathResource;

import com.nguyenduchoc.bt8.entity.Category;
import com.nguyenduchoc.bt8.entity.Product;
import com.nguyenduchoc.bt8.entity.ProductImage;
import com.nguyenduchoc.bt8.repository.CategoryRepository;
import com.nguyenduchoc.bt8.repository.ProductRepository;

@Configuration
@ConditionalOnProperty(prefix = "app.demo-data", name = "enabled", havingValue = "true")
public class DemoDataConfig {

    @Bean
    ApplicationRunner seedProducts(ProductRepository repository, CategoryRepository categories,
                                   @Value("${app.upload-dir:uploads/products}") String uploadDir) {
        return args -> {
            if (repository.count() > 0) {
                return;
            }
            Path imageDirectory = Path.of(uploadDir).toAbsolutePath().normalize();
            Files.createDirectories(imageDirectory);
            Category computers = demoCategory(categories, imageDirectory, "Máy tính và màn hình", "laptop.png", 101);
            Category mobile = demoCategory(categories, imageDirectory, "Điện thoại và máy tính bảng", "phone.png", 102);
            Category accessories = demoCategory(categories, imageDirectory, "Phụ kiện máy tính", "keyboard.png", 103);
            Category audio = demoCategory(categories, imageDirectory, "Âm thanh", "headphones.png", 104);
            Category storage = demoCategory(categories, imageDirectory, "Thiết bị lưu trữ", "ssd.png", 105);
            String laptopImage = "26f83513-63b1-4485-8f00-000000000005.png";
            String laptopSideImage = "26f83513-63b1-4485-8f00-000000000013.png";
            String mouseImage = "26f83513-63b1-4485-8f00-000000000006.png";
            String keyboardImage = "26f83513-63b1-4485-8f00-000000000007.png";
            String keyboardTopImage = "26f83513-63b1-4485-8f00-000000000014.png";
            String monitorImage = "26f83513-63b1-4485-8f00-000000000008.png";
            String headphonesImage = "26f83513-63b1-4485-8f00-000000000009.png";
            String ssdImage = "26f83513-63b1-4485-8f00-000000000010.png";
            String webcamImage = "26f83513-63b1-4485-8f00-000000000011.png";
            String standImage = "26f83513-63b1-4485-8f00-000000000012.png";
            String phoneImage = "26f83513-63b1-4485-8f00-000000000001.png";
            String phoneBackImage = "26f83513-63b1-4485-8f00-000000000015.png";
            String tabletImage = "26f83513-63b1-4485-8f00-000000000002.png";
            String speakerImage = "26f83513-63b1-4485-8f00-000000000003.png";
            String cameraImage = "26f83513-63b1-4485-8f00-000000000004.png";
            copyDemoImage("laptop.png", laptopImage, imageDirectory);
            copyDemoImage("laptop-side.png", laptopSideImage, imageDirectory);
            copyDemoImage("mouse.png", mouseImage, imageDirectory);
            copyDemoImage("keyboard.png", keyboardImage, imageDirectory);
            copyDemoImage("keyboard-top.png", keyboardTopImage, imageDirectory);
            copyDemoImage("monitor.png", monitorImage, imageDirectory);
            copyDemoImage("headphones.png", headphonesImage, imageDirectory);
            copyDemoImage("ssd.png", ssdImage, imageDirectory);
            copyDemoImage("webcam.png", webcamImage, imageDirectory);
            copyDemoImage("stand.png", standImage, imageDirectory);
            copyDemoImage("phone.png", phoneImage, imageDirectory);
            copyDemoImage("phone-back.png", phoneBackImage, imageDirectory);
            copyDemoImage("tablet.png", tabletImage, imageDirectory);
            copyDemoImage("speaker.png", speakerImage, imageDirectory);
            copyDemoImage("camera.png", cameraImage, imageDirectory);
            repository.saveAll(List.of(
                    productWithImages("Laptop Dell Inspiron", "Máy tính xách tay phục vụ học tập và làm việc.",
                            "18500000.00", 10, computers, laptopImage, laptopSideImage),
                    productWithImages("Chuột Logitech M185", "Chuột không dây nhỏ gọn.", "289000.00", 50, accessories, mouseImage),
                    productWithImages("Bàn phím cơ AKKO", "Bàn phím cơ với đèn nền RGB.",
                            "1290000.00", 25, accessories, keyboardImage, keyboardTopImage),
                    productWithImages("Màn hình LG 24 inch", "Màn hình Full HD cho góc làm việc.", "3290000.00", 12, computers, monitorImage),
                    productWithImages("Tai nghe Sony", "Tai nghe chụp tai cho học tập và giải trí.", "890000.00", 30, audio, headphonesImage),
                    productWithImages("Ổ cứng SSD 1TB", "Lưu trữ tốc độ cao.", "1690000.00", 18, storage, ssdImage),
                    productWithImages("Webcam Full HD", "Hình ảnh rõ nét cho cuộc họp trực tuyến.", "650000.00", 22, accessories, webcamImage),
                    productWithImages("Giá đỡ laptop", "Giá đỡ điều chỉnh độ cao.", "390000.00", 35, accessories, standImage),
                    productWithImages("Điện thoại thông minh", "Điện thoại màn hình lớn cho công việc và giải trí.",
                            "9990000.00", 16, mobile, phoneImage, phoneBackImage),
                    productWithImages("Máy tính bảng", "Máy tính bảng mỏng nhẹ, phù hợp học tập và làm việc.",
                            "6490000.00", 14, mobile, tabletImage),
                    productWithImages("Loa Bluetooth", "Loa di động kết nối không dây.", "1290000.00", 28, audio, speakerImage),
                    productWithImages("Máy ảnh kỹ thuật số", "Máy ảnh nhỏ gọn để lưu giữ khoảnh khắc.", "12500000.00", 8, null, cameraImage)
            ));
        };
    }

    private void copyDemoImage(String resourceName, String fileName, Path imageDirectory) throws IOException {
        Path target = imageDirectory.resolve(fileName);
        if (Files.notExists(target)) {
            try (InputStream input = new ClassPathResource("demo-images/" + resourceName).getInputStream()) {
                Files.copy(input, target);
            }
        }
    }

    private Category demoCategory(CategoryRepository categories, Path imageDirectory, String name,
                                  String resourceName, int imageNumber) throws IOException {
        var existing = categories.findFirstByCategoryNameIgnoreCaseOrderByCategoryIdAsc(name);
        if (existing.isPresent()) {
            return existing.get();
        }
        String icon = "26f83513-63b1-4485-8f00-%012d.png".formatted(imageNumber);
        copyDemoImage(resourceName, icon, imageDirectory);
        Category category = new Category();
        category.setCategoryName(name);
        category.setIcon(icon);
        return categories.save(category);
    }

    private Product productWithImages(String name, String description, String price, int quantity,
                                      Category category, String... images) {
        Product product = product(name, description, price, quantity);
        product.setCategory(category);
        for (int index = 0; index < images.length; index++) {
            ProductImage productImage = new ProductImage();
            productImage.setImageUrl(images[index]);
            productImage.setPrimary(index == 0);
            productImage.setDisplayOrder(index);
            product.addImage(productImage);
        }
        return product;
    }

    private Product product(String name, String description, String price, int quantity) {
        Product product = new Product();
        product.setName(name);
        product.setDescription(description);
        product.setPrice(new BigDecimal(price));
        product.setQuantity(quantity);
        return product;
    }
}
