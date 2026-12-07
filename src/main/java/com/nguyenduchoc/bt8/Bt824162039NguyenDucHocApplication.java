package com.nguyenduchoc.bt8;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;

import io.swagger.v3.oas.annotations.OpenAPIDefinition;
import io.swagger.v3.oas.annotations.info.Info;

@SpringBootApplication
@OpenAPIDefinition(info = @Info(title = "BT8 - API quản lý sản phẩm và danh mục", version = "1.0"))
public class Bt824162039NguyenDucHocApplication {

	public static void main(String[] args) {
		SpringApplication.run(Bt824162039NguyenDucHocApplication.class, args);
	}

}
