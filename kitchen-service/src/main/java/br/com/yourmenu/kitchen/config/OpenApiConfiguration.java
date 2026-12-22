package br.com.yourmenu.kitchen.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfiguration {
    @Bean
    OpenAPI kitchenOpenApi(BuildProperties build) {
        return new OpenAPI().info(new Info().title("YourMenu Kitchen API").version(build.getVersion())
                .description("API privada de fila e preparo por UUID de estabelecimento para o serviço de pedidos."))
                .components(new Components().addSecuritySchemes("serviceBearer",
                        new SecurityScheme().type(SecurityScheme.Type.HTTP).scheme("bearer")));
    }
}
