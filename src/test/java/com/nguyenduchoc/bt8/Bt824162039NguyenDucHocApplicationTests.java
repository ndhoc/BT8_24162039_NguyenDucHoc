package com.nguyenduchoc.bt8;

import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

import com.nguyenduchoc.bt8.dto.ProductDTO;
import com.nguyenduchoc.bt8.service.CategoryService;
import com.nguyenduchoc.bt8.service.ProductService;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:bt8context",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.demo-data.enabled=false"
})
@AutoConfigureMockMvc
class Bt824162039NguyenDucHocApplicationTests {

	@Autowired
	private MockMvc mvc;

	@Autowired
	private CategoryService categories;

	@Autowired
	private ProductService products;

	@Test
	void missingCategoryFieldsReturnTheApiErrorFormat() throws Exception {
		mvc.perform(multipart("/api/category/addCategory"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(false))
				.andExpect(jsonPath("$.message").value("Thiếu trường categoryName"));
		mvc.perform(post("/api/category/getCategory"))
				.andExpect(status().isBadRequest())
				.andExpect(jsonPath("$.status").value(false))
				.andExpect(jsonPath("$.message").value("Thiếu tham số id"));
	}

	@Test
	void swaggerDocumentsCategorySuccessAndErrors() throws Exception {
		mvc.perform(get("/v3/api-docs"))
				.andExpect(status().isOk())
				.andExpect(jsonPath("$.paths['/api/category/addCategory'].post.responses['201'].content['application/json'].schema").exists())
				.andExpect(jsonPath("$.paths['/api/category/addCategory'].post.responses['400']").exists())
				.andExpect(jsonPath("$.paths['/api/category/addCategory'].post.responses['409']").exists())
				.andExpect(jsonPath("$.paths['/api/category/deleteCategory'].delete.responses['404']").exists());
	}

	@Test
	void graphqlHomeUsesNumericPriceOrderAndFiltersByCategory() throws Exception {
		Long categoryId = categories.create("Thiết bị GraphQL", null).categoryId();
		Long expensive = products.create(product("Bàn phím", "100.25", categoryId)).getId();
		Long cheapest = products.create(product("Cáp", "2.09", null)).getId();
		Long middle = products.create(product("Chuột", "10.01", categoryId)).getId();
		try {
			mvc.perform(post("/graphql").contentType(APPLICATION_JSON).content("""
					{"query":"query($categoryId: ID!) { productsByPrice { name price } productsByCategory(categoryId: $categoryId) { name } }",
					 "variables":{"categoryId":"%d"}}
					""".formatted(categoryId)))
					.andExpect(status().isOk())
					.andExpect(jsonPath("$.errors").doesNotExist())
					.andExpect(jsonPath("$.data.productsByPrice[*].price")
							.value(org.hamcrest.Matchers.contains("2.09", "10.01", "100.25")))
					.andExpect(jsonPath("$.data.productsByCategory[*].name")
							.value(org.hamcrest.Matchers.contains("Chuột", "Bàn phím")));
		} finally {
			products.delete(expensive);
			products.delete(cheapest);
			products.delete(middle);
			categories.delete(categoryId);
		}
	}

	private static ProductDTO product(String name, String price, Long categoryId) {
		ProductDTO dto = new ProductDTO();
		dto.setName(name);
		dto.setPrice(new BigDecimal(price));
		dto.setQuantity(1);
		dto.setCategoryId(categoryId);
		return dto;
	}

}
