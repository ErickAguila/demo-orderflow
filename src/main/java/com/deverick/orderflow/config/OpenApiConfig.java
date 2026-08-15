package com.deverick.orderflow.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI orderFlowOpenAPI() {

        return new OpenAPI().info(new Info().title("OrderFlow API").description("""
                API para gestión de productos,
                inventario y pedidos.
                
                Proyecto demostrativo desarrollado
                con Java y Spring Boot.
                """).version("1.0.0").contact(new Contact().name("Erick Aguila")).license(new License().name("MIT")));
    }
}
