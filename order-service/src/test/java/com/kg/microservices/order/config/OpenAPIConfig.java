package com.kg.microservices.order.config;

import io.swagger.v3.oas.models.ExternalDocumentation;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.info.License;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenAPIConfig {

  @Value("${spring.application.name}")
  private String serviceName;

  @Bean
  public OpenAPI productServiceAPIDocs() {
    return new OpenAPI()
        .info(new Info()
            .title("Product Service API")
            .description("This is Product Service API documentation")
            .version("v0.0.1")
            .license(new License().name("Apache 2.0")))
        .externalDocs(new ExternalDocumentation()
            .description(String.format("You can refer to the %s wiki Documentation", serviceName))
            .url("https://service-url/docs")
        );
  }
}
