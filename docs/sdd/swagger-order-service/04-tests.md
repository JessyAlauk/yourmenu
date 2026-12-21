# Tests

- Revisão 1
- Entradas. [Plan](01-plan.md) r1, [Arch](02-arch.md) r1 e [Implementation](03-implementation.md) r1, liberados.
- Status Concluído

## Cobertura unitária

| Cenário | Critério | Arquivo e caso de teste | Resultado |
| --- | --- | --- | --- |
| TU-01 | CA-01 | `order-service/src/test/java/br/com/yourmenu/order/config/OpenApiConfigurationTest.java`, caso `publishesApprovedMetadataWithTheVersionFromBuildProperties`. | Passou. O objeto `Info` contém o título e a descrição aprovados e a versão de teste `2.4.0-test` fornecida por `BuildProperties`. |

## Infraestrutura de testes alterada

| Caminho | Alteração | Referência no Arch |
| --- | --- | --- |
| Não se aplica | O caso usa a tarefa unitária existente e instancia a configuração diretamente com propriedades em memória. | TU-01 |

## Execução

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `GRADLE_USER_HOME=/tmp/order-gradle.yluTjH ./gradlew test --no-daemon` no diretório `order-service` | BUILD SUCCESSFUL. 23 testes executados em 8 suítes, zero falhas, erros ou testes ignorados. | Relatórios XML em `order-service/build/test-results/test/`, incluindo `TEST-br.com.yourmenu.order.config.OpenApiConfigurationTest.xml`. |

A execução usou acesso autorizado à interface local para coordenar locks do Gradle e ao Maven Central para resolver as dependências de teste ausentes do cache.

## Bloqueios

Nenhum. As verificações complementares do JSON OpenAPI e do Swagger UI em execução estão atribuídas a Review no Arch r1.
