# Implementation

- Revisão 1
- Entradas. [Plan](01-plan.md) revisão 1 e [Arch](02-arch.md) revisão 1, ambos confirmados e liberados.
- Status Concluído

## Código entregue

| Arquivo | Alteração | Atividade e critério |
| --- | --- | --- |
| `order-service/build.gradle` | Adiciona o starter SpringDoc 3.1.0 e gera o recurso com a versão Gradle, com exclusão do carimbo de data e hora. | AT-01, CA-01, CA-02 |
| `order-service/src/main/java/br/com/yourmenu/order/config/OpenApiConfiguration.java` | Declara o bean OpenAPI com título, descrição e versão vinda de BuildProperties. | AT-01, CA-01, CA-02 |

## Verificações executadas

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `GRADLE_USER_HOME=/tmp/order-gradle.yluTjH ./gradlew bootJar -x test --no-daemon` | BUILD SUCCESSFUL. Cinco tarefas de build executadas. | JAR executável em `order-service/build/libs/order-service-0.0.1-SNAPSHOT.jar`. |
| `unzip -p build/libs/order-service-0.0.1-SNAPSHOT.jar META-INF/build-info.properties` | Recurso empacotado com `build.version=0.0.1-SNAPSHOT`. | JAR contém a classe OpenApiConfiguration e a biblioteca do starter SpringDoc WebMVC UI 3.1.0. |

O build usou o cache Gradle gravável já disponível em `/tmp/order-gradle.yluTjH` e execução escalada autorizada para coordenação local do Gradle e resolução das dependências.

## Bloqueios e informações para Tests

Sem bloqueios. Para TU-01, invoque `new OpenApiConfiguration().orderOpenApi(buildProperties)` com uma versão de teste em BuildProperties. As conferências HTTP e no navegador são atribuições de Review conforme Arch r1.
