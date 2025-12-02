package org.techtest.swagger;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;

@Configuration
public class SwaggerConfig {

    @Bean
    public OpenAPI customOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Order Service")
                        .description("THIS APPLICATION PROVIDES CRUD ENDPOINTS Order Service")
                        .version("1.0.0")
                        .termsOfService("TERMS OF SERVICE URL")
                        .contact(new Contact().name("Order Service").email("").url(""))
                        .license(new License().name("Order License").url("LICENSE URL")));
    }
}