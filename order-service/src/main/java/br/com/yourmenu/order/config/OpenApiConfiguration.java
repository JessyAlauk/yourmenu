package br.com.yourmenu.order.config;

import io.swagger.v3.oas.models.Components;
import io.swagger.v3.oas.models.OpenAPI;
import io.swagger.v3.oas.models.Operation;
import io.swagger.v3.oas.models.PathItem;
import io.swagger.v3.oas.models.info.Info;
import io.swagger.v3.oas.models.media.Content;
import io.swagger.v3.oas.models.media.MediaType;
import io.swagger.v3.oas.models.media.ObjectSchema;
import io.swagger.v3.oas.models.media.Schema;
import io.swagger.v3.oas.models.media.StringSchema;
import io.swagger.v3.oas.models.parameters.RequestBody;
import io.swagger.v3.oas.models.parameters.PathParameter;
import io.swagger.v3.oas.models.responses.ApiResponse;
import io.swagger.v3.oas.models.responses.ApiResponses;
import io.swagger.v3.oas.models.security.SecurityRequirement;
import io.swagger.v3.oas.models.security.SecurityScheme;
import org.springdoc.core.customizers.OpenApiCustomizer;
import org.springframework.boot.info.BuildProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.util.List;

@Configuration(proxyBeanMethods = false)
public class OpenApiConfiguration {
    private static final String BASE = "/establishments/{slug}";
    private static final String STAFF = "staffSession";
    private static final String CUSTOMER = "customerSession";
    private static final String CSRF = "csrf";

    @Bean
    public OpenAPI orderOpenApi(BuildProperties buildProperties) {
        return new OpenAPI().info(new Info()
                .title("YourMenu Order API")
                .description("Cadastro temporário, cardápio, pedidos, ocupação de mesas, fachada da cozinha e baixa externa. "
                        + "A SPA usa estas operações pelo prefixo /api do proxy.")
                .version(buildProperties.getVersion()))
                .components(new Components()
                        .addSchemas("ErrorResponseDTO", new ObjectSchema()
                                .addProperty("code", new StringSchema())
                                .addProperty("message", new StringSchema()))
                        .addSecuritySchemes(STAFF, cookie("JSESSIONID"))
                        .addSecuritySchemes(CUSTOMER, cookie(SecurityConfiguration.CUSTOMER_COOKIE + "{slug}").description("Cookie opaco específico do slug"))
                        .addSecuritySchemes(CSRF, new SecurityScheme().type(SecurityScheme.Type.APIKEY)
                                .in(SecurityScheme.In.HEADER).name("X-XSRF-TOKEN")));
    }

    @Bean
    OpenApiCustomizer orderContracts() {
        return api -> {
            var paths = api.getPaths();
            var credentials = new ObjectSchema().addProperty("username", new StringSchema())
                    .addProperty("password", new StringSchema().format("password"));
            credentials.setRequired(List.of("username", "password"));
            paths.addPathItem(BASE + "/login", new PathItem().post(sessionMutation("Entra como integrante da equipe")
                    .requestBody(new RequestBody().required(true)
                            .content(new Content().addMediaType("application/x-www-form-urlencoded",
                                    new MediaType().schema(credentials))))));
            paths.addPathItem(BASE + "/logout", new PathItem().post(sessionMutation("Encerra a sessão atual")));
            paths.forEach((absolute, definition) -> {
                if (!absolute.startsWith(BASE)) {
                    return;
                }
                definition.addParametersItem(new PathParameter().name("slug").required(true)
                        .description("Slug público do estabelecimento").schema(new StringSchema()));
                String path = absolute.substring(BASE.length());
                definition.readOperationsMap().forEach((method, operation) -> {
                boolean mutable = method != PathItem.HttpMethod.GET;
                boolean join = path.endsWith("/customers");
                boolean kitchen = path.startsWith("/kitchen") || path.endsWith("/status");
                boolean occupancy = path.startsWith("/occupancies");
                boolean admin = path.startsWith("/admin");
                boolean session = path.equals("/session") || path.equals("/csrf")
                        || path.equals("/login") || path.equals("/logout");
                operation.setTags(List.of(kitchen ? "Cozinha" : occupancy ? "Ocupação"
                        : admin ? "Administração" : session ? "Sessão"
                        : path.equals("/menu-items") ? "Cardápio" : "Pedidos"));
                boolean publicRead = !mutable && (path.isEmpty() || path.equals("/") || path.equals("/csrf")
                        || path.equals("/menu-items") || path.endsWith("/availability"));
                if (publicRead) {
                    addError(operation, "404", "Estabelecimento ou recurso público indisponível");
                    return;
                }
                var requirement = new SecurityRequirement();
                if (mutable) {
                    requirement.addList(CSRF);
                }
                if (path.equals("/session") || path.equals("/logout")) {
                    var staff = new SecurityRequirement().addList(STAFF);
                    if (mutable) {
                        staff.addList(CSRF);
                    }
                    operation.addSecurityItem(staff);
                    requirement.addList(CUSTOMER);
                } else if (!join && !session) {
                    requirement.addList(kitchen || occupancy || admin ? STAFF : CUSTOMER);
                }
                operation.addSecurityItem(requirement);
                addError(operation, "401", "Sessão ausente, revogada ou credencial inválida");
                addError(operation, "403", "Sem permissão ou token CSRF inválido");
                if (mutable) {
                    addError(operation, "400", "Campos inválidos");
                }
                if (absolute.contains("{")) {
                    addError(operation, "404", "Recurso inexistente ou fora da comanda da sessão");
                }
                if (mutable && (occupancy || kitchen || admin || path.endsWith("/submit"))) {
                    addError(operation, "409", admin ? "Ocupação aberta ou total legado indeterminado"
                            : occupancy ? "Conflito de ocupação, telefone ativo ou entrega pendente"
                            : "Transição de estado inválida");
                }
                if (kitchen) {
                    addError(operation, "503", "Serviço da cozinha indisponível");
                }
                if (path.endsWith("/submit")) {
                    addError(operation, "422", "Idade insuficiente para o pedido de bebida alcoólica");
                }
                });
            });
        };
    }

    private Operation sessionMutation(String summary) {
        return new Operation().summary(summary).responses(new ApiResponses()
                .addApiResponse("204", new ApiResponse().description("Operação concluída")));
    }

    private SecurityScheme cookie(String name) {
        return new SecurityScheme().type(SecurityScheme.Type.APIKEY).in(SecurityScheme.In.COOKIE).name(name);
    }

    private void addError(Operation operation, String code, String description) {
        operation.getResponses().addApiResponse(code, new ApiResponse().description(description)
                .content(new Content().addMediaType("application/json",
                        new MediaType().schema(new Schema<Object>().$ref("#/components/schemas/ErrorResponseDTO")))));
    }
}
