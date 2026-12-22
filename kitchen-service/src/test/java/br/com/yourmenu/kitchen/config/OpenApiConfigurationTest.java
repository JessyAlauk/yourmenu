package br.com.yourmenu.kitchen.config;

import org.junit.jupiter.api.Test;
import org.springframework.boot.info.BuildProperties;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OpenApiConfigurationTest {
    @Test
    void documentsVersionAndPrivateBearerAuthentication() {
        var props = new Properties();
        props.setProperty("version", "1.2.3-test");
        var api = new OpenApiConfiguration().kitchenOpenApi(new BuildProperties(props));
        assertEquals("YourMenu Kitchen API", api.getInfo().getTitle());
        assertEquals("1.2.3-test", api.getInfo().getVersion());
        assertEquals("bearer", api.getComponents().getSecuritySchemes().get("serviceBearer").getScheme());
    }
}
