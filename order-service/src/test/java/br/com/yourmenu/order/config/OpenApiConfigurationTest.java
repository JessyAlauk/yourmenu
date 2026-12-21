package br.com.yourmenu.order.config;

import io.swagger.v3.oas.models.info.Info;
import org.junit.jupiter.api.Test;
import org.springframework.boot.info.BuildProperties;

import java.util.Properties;

import static org.assertj.core.api.Assertions.assertThat;

class OpenApiConfigurationTest {

    @Test
    void publishesApprovedMetadataWithTheVersionFromBuildProperties() {
        var buildProperties = new Properties();
        buildProperties.setProperty("version", "2.4.0-test");

        Info info = new OpenApiConfiguration()
                .orderOpenApi(new BuildProperties(buildProperties))
                .getInfo();

        assertThat(info).isNotNull();
        assertThat(info.getTitle()).isEqualTo("YourMenu Order API");
        assertThat(info.getDescription())
                .isEqualTo("Manages customer tabs, orders, and kitchen fulfillment workflows for YourMenu.");
        assertThat(info.getVersion()).isEqualTo("2.4.0-test");
    }
}
