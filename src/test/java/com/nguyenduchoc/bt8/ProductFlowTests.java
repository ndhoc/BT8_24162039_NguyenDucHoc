package com.nguyenduchoc.bt8;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.redirectedUrl;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Base64;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.mock.web.MockMultipartFile;
import org.springframework.test.web.servlet.MockMvc;

import com.nguyenduchoc.bt8.dto.ProductDTO;
import com.nguyenduchoc.bt8.repository.ProductImageRepository;
import com.nguyenduchoc.bt8.repository.ProductRepository;
import com.nguyenduchoc.bt8.service.ProductService;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:vd3flow;DB_CLOSE_DELAY=-1",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.demo-data.enabled=false",
        "app.upload-dir=target/test-uploads/products"
})
@AutoConfigureMockMvc
class ProductFlowTests {
    private static final byte[] PNG = Base64.getDecoder().decode(
            "iVBORw0KGgoAAAANSUhEUgAAAAEAAAABCAQAAAC1HAwCAAAAC0lEQVR42mP8/x8AAwMCAO+/lXcAAAAASUVORK5CYII=");

    @Autowired private ProductService service;
    @Autowired private ProductRepository repository;
    @Autowired private ProductImageRepository imageRepository;
    @Autowired private MockMvc mvc;

    @Test
    void multipleImagesPrimaryPromotionAndProductDeletion() throws Exception {
        repository.deleteAll();
        ProductDTO create = product("Máy tính bảng", 200);
        create.setImageFiles(List.of(image("front.png"), image("back.png")));
        ProductDTO created = service.create(create);
        Long id = created.getId();
        assertThat(created.getImages()).hasSize(2);
        assertThat(created.getImages().get(0).getPrimary()).isTrue();
        assertThat(created.getImages().get(1).getPrimary()).isFalse();
        assertThat(created.getImages().get(0).getDisplayOrder()).isZero();
        assertThat(created.getImages().get(1).getDisplayOrder()).isEqualTo(1);
        assertThat(imageRepository.countByProductId(id)).isEqualTo(2);

        Path directory = Path.of("target/test-uploads/products");
        String firstFile = created.getImages().get(0).getImageUrl();
        String secondFile = created.getImages().get(1).getImageUrl();
        assertThat(Files.exists(directory.resolve(firstFile))).isTrue();
        mvc.perform(get("/uploads/products/" + firstFile)).andExpect(status().isOk());
        mvc.perform(get("/products/edit/" + id))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Hình ảnh hiện tại")))
                .andExpect(content().string(org.hamcrest.Matchers.containsString("multiple")));

        ProductDTO update = product("Máy tính bảng mới", 250);
        service.update(id, update);
        assertThat(service.findById(id).getImages()).hasSize(2);
        update.setImageFiles(List.of(image("detail.png")));
        assertThat(service.update(id, update).getImages()).hasSize(3);
        assertThat(imageRepository.countByProductId(id)).isEqualTo(3);
        assertThat(service.findAll("MÁY", 0, 5).getTotalElements()).isEqualTo(1);

        mvc.perform(post("/products/image/delete/" + created.getImages().get(0).getId()))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products/edit/" + id));
        ProductDTO afterDelete = service.findById(id);
        assertThat(afterDelete.getImages()).hasSize(2);
        assertThat(afterDelete.getImages().get(0).getPrimary()).isTrue();
        assertThat(afterDelete.getImages().get(0).getImageUrl()).isEqualTo(secondFile);
        assertThat(Files.exists(directory.resolve(firstFile))).isFalse();

        mvc.perform(get("/products?keyword=Máy"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString(secondFile)));
        List<String> remainingFiles = afterDelete.getImages().stream().map(image -> image.getImageUrl()).toList();
        mvc.perform(post("/products/delete/" + id))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));
        assertThat(repository.existsById(id)).isFalse();
        assertThat(imageRepository.countByProductId(id)).isZero();
        assertThat(remainingFiles).allSatisfy(file -> assertThat(Files.exists(directory.resolve(file))).isFalse());
    }

    @Test
    void multipartFormAcceptsSeveralImagesAndRejectsInvalidFiles() throws Exception {
        repository.deleteAll();
        mvc.perform(multipart("/products/create")
                        .param("name", "")
                        .param("price", "-1")
                        .param("quantity", "-2"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Tên sản phẩm không được để trống")));
        mvc.perform(multipart("/products/create")
                        .file(new MockMultipartFile("imageFiles", "fake.png", "image/png", "not an image".getBytes()))
                        .param("name", "Hợp lệ")
                        .param("price", "10")
                        .param("quantity", "1"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Chỉ chấp nhận ảnh")));
        assertThat(repository.count()).isZero();

        mvc.perform(multipart("/products/create")
                        .file(image("one.png"))
                        .file(image("two.png"))
                        .param("name", "Sản phẩm từ form")
                        .param("price", "10")
                        .param("quantity", "1"))
                .andExpect(status().is3xxRedirection())
                .andExpect(redirectedUrl("/products"));
        assertThat(repository.count()).isEqualTo(1);
        Long id = repository.findAll().getFirst().getId();
        assertThat(service.findById(id).getImages()).hasSize(2);
        service.delete(id);
    }

    @Test
    void homeAndAboutStillRender() throws Exception {
        mvc.perform(get("/"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Chào mừng đến trang quản lý sản phẩm")));
        mvc.perform(get("/about"))
                .andExpect(status().isOk())
                .andExpect(content().string(org.hamcrest.Matchers.containsString("Giới thiệu")));
    }

    private MockMultipartFile image(String name) {
        return new MockMultipartFile("imageFiles", name, "image/png", PNG);
    }

    private ProductDTO product(String name, int price) {
        ProductDTO dto = new ProductDTO();
        dto.setName(name);
        dto.setPrice(BigDecimal.valueOf(price));
        dto.setQuantity(2);
        dto.setDescription("Mô tả");
        return dto;
    }
}
