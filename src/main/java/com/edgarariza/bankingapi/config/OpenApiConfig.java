package com.edgarariza.bankingapi.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Contact;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class OpenApiConfig {

    @Bean
    public OpenAPI bankingApiOpenAPI() {
        return new OpenAPI()
                .info(new Info()
                        .title("Banking Account API")
                        .description("API REST para la gestión de cuentas bancarias: alta, consulta, depósitos, retiradas y transferencias.")
                        .version("1.0.0")
                        .contact(new Contact()
                                .name("Edgar F. Ariza")
                                .url("https://github.com/edgarfariza")));
    }
}
