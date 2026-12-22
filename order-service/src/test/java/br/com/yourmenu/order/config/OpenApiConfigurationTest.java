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

        var specification = new OpenApiConfiguration().orderOpenApi(new BuildProperties(buildProperties));
        Info info = specification.getInfo();
        assertThat(specification.getComponents().getSecuritySchemes())
                .containsKeys("staffSession", "customerSession", "csrf");

        assertThat(info).isNotNull();
        assertThat(info.getTitle()).isEqualTo("YourMenu Order API");
        assertThat(info.getDescription())
                .contains("Cadastro temporário", "baixa externa");
        assertThat(info.getVersion()).isEqualTo("2.4.0-test");
    }
}
