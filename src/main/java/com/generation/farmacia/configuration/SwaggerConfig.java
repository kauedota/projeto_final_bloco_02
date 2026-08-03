package com.generation.farmacia.configuration;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;

/**
 * Documentação da API (Swagger UI: http://localhost:8080/swagger-ui.html).
 *
 * O SecurityScheme "bearerAuth" faz aparecer o botão "Authorize" no Swagger,
 * onde você cola o token para testar os endpoints protegidos.
 */
@Configuration
public class SwaggerConfig {

	@Bean
	OpenAPI springFarmaciaOpenAPI() {
		return new OpenAPI()
				.info(new Info()
						.title("Projeto Farmácia")
						.description("Sistema de Comércio Eletrônico de uma Farmácia")
						.version("v0.0.1")
						.license(new License()
								.name("Generation Brasil")
								.url("https://brazil.generation.org/"))
						.contact(new Contact()
								.name("Kaue")
								.url("https://github.com/kauedota")
								.email("kauedota@gmail.com")))
				.components(new Components()
						.addSecuritySchemes("bearerAuth", new SecurityScheme()
								.type(SecurityScheme.Type.HTTP)
								.scheme("bearer")
								.bearerFormat("JWT")))
				.addSecurityItem(new SecurityRequirement().addList("bearerAuth"));
	}

}
