package com.nguyenduchoc.bt8;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import com.nguyenduchoc.bt8.service.CategoryService;
import com.nguyenduchoc.bt8.service.ProductService;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:bt8demodata",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.demo-data.enabled=true",
        "app.upload-dir=target/test-uploads/demo-catalog"
})
class DemoDataTests {
    @Autowired
    private CategoryService categories;

    @Autowired
    private ProductService products;

    @Test
    void freshH2DemoSupportsFilteringByEverySampleCategory() {
        assertThat(products.findByPriceAscending(null)).hasSize(12);
        assertThat(categories.findAll()).hasSize(5).allSatisfy(category ->
                assertThat(products.findByPriceAscending(category.categoryId())).isNotEmpty());
    }
}
