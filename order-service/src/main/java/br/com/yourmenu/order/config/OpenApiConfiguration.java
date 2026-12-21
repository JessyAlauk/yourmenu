package br.com.yourmenu.order.config;

import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.info.Info;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfiguration {

    @Bean
    public OpenAPI orderOpenApi(BuildProperties buildProperties) {
        return new OpenAPI().info(new Info()
                .title("YourMenu Order API")
                .description("Manages customer tabs, orders, and kitchen fulfillment workflows for YourMenu.")
                .version(buildProperties.getVersion()));
    }
}
