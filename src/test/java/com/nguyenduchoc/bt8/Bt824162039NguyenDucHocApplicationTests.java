package com.nguyenduchoc.bt8;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = {
        "spring.datasource.url=jdbc:h2:mem:bt8context",
        "spring.jpa.hibernate.ddl-auto=create-drop",
        "app.demo-data.enabled=false"
})
@AutoConfigureMockMvc
class Bt824162039NguyenDucHocApplicationTests {

	@Autowired
	private MockMvc mvc;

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

}
