# Tests

- Revisão 1
- Entradas [Plan r2](01-plan.md), [Arch r2](02-arch.md) e [Implementation r1](03-implementation.md)
- Status **Concluído**

## Cobertura unitária

| Cenário | Critério | Arquivo e caso de teste | Resultado |
| --- | --- | --- | --- |
| TU-01 | CA-01 | `InsertCustomerUseCaseTest.shouldInsertCustomerWhenSuccessful` | Passou. Verificou a consulta pelo telefone e os dados encaminhados para gravação. |
| TU-02 | CA-01 | `InsertCustomerUseCaseTest.shouldRejectDuplicatePhoneWithoutSaving` | Passou. Telefone duplicado rejeitado sem gravação. |
| TU-03 | CA-01 | `FindCustomerByIdUseCaseTest.shouldFindCustomerById` e `shouldRejectUnknownCustomerId` | Ambos passaram. |
| TU-04 | CA-01 | `FindAllUseCaseTest.shouldReturnAllCustomers` e `shouldReturnEmptyList` | Ambos passaram. |
| TU-05 | CA-01 | `FindCustomerByFirstNameUseCaseTest.shouldFindCustomerByFirstName` e `shouldReturnEmptyListWhenNoNameMatches` | Ambos passaram. |
| TU-06 | CA-01 | `UpdateCustomerUseCaseTest.shouldUpdateCustomerWithAvailablePhone` e `shouldUpdateCustomerWithOmittedPhone` | Ambos passaram. |
| TU-07 | CA-01 | `UpdateCustomerUseCaseTest.shouldRejectPhoneAssignedToAnotherCustomer` | Passou. A atualização não foi chamada. |
| TU-08 | CA-01 | `DeleteCustomerUseCaseTest.shouldDeleteCustomerById` e `shouldPropagateMissingCustomer` | Ambos passaram. |
| TU-09 | CA-01 | `CustomerGatewayImplTest.shouldPreserveOmittedFieldsWhenUpdating` | Passou. O patch preservou UUID e campos omitidos. |
| TU-10 | CA-01 | `CustomerGatewayImplTest.shouldRejectUpdateForUnknownCustomerWithoutSaving` e `shouldRejectDeleteForUnknownCustomerWithoutDeleting` | Ambos passaram. O repositório não recebeu mutações indevidas. |
| TU-11 | CA-01 | `UpdateCustomerUseCaseTest.shouldPropagateMissingCustomer` | Passou. |
| Adicionais | CA-01 | `CustomerGatewayImplTest` cobre o mapeamento de cadastro, argumento nulo e busca por nome com e sem correspondências | Quatro testes passaram. |

## Cobertura de integração

| Critério | Caso | Evidência |
| --- | --- | --- |
| CA-02 | `CustomerControllerIT.shouldCreateReadListSearchPatchAndDeleteCustomer` | 201 no cadastro, 200 na consulta, listagem e busca parcial sem distinção de caixa, lista vazia sem correspondências. PATCH preserva dados omitidos em releitura. DELETE retorna 204 sem corpo e a próxima consulta retorna 404. |
| CA-03 | `shouldRejectMissingRequiredFieldsWithoutCreatingCustomer` e `shouldRejectInvalidPhoneOnCreateAndPatch` | HTTP 400 com identificação dos campos e releitura por listagem ou UUID. |
| CA-03 | `shouldRejectDuplicatePhoneOnCreateAndKeepOriginalCustomer` e `shouldRejectDuplicatePhoneOnPatchAndKeepBothCustomers` | HTTP 400 e releituras confirmam a preservação dos clientes e das contagens. |
| CA-03 | `shouldReturnNotFoundForUnknownCustomerWithoutChangingExistingCustomer` | HTTP 404 em GET, PATCH e DELETE de UUID ausente. Releituras confirmam o conteúdo e a quantidade após as mutações rejeitadas. |
| CA-04 | Cenários unitários e HTTP de atualização e exclusão | Nenhuma falha de produção reproduzida nos cenários aprovados. A análise e o build constam em Implementation r1. |
| CA-05 | `YourmenuApplicationTests.contextLoadsWithInMemoryH2` | Metadados JDBC conferidos como produto H2 e URL com prefixo `jdbc:h2:mem:yourmenu-`. O relatório registra driver H2 JDBC Driver, dialeto H2Dialect e versão 2.4.240. |

## Infraestrutura de testes alterada

| Caminho | Alteração | Referência no Arch |
| --- | --- | --- |
| `customer-service/build.gradle` | Tarefas com filtros exclusivos no mesmo source set. `test` roda unidades sem Spring. `integrationTest` roda classes `*IT` e o teste de inicialização. | AT-03, AT-04, AT-05 |
| `customer-service/src/test/resources/application-integration.yml` | Substitui `src/test/resources/application.yml` por perfil dedicado, com H2 em memória, identificador por contexto, driver e dialeto H2 explícitos, Hibernate `create-drop` e Flyway desativado. | AT-04, AT-05 |
| `YourmenuApplicationTests.java` e `CustomerControllerIT.java` | Perfil `integration` e servidor em porta aleatória. A suíte HTTP limpa a tabela por cenário e usa uma especificação REST Assured própria. | AT-04, AT-05 |

## Execução

A execução no diretório `customer-service` usou Java 25.0.3, Gradle Wrapper 9.8.1, Spring Boot 4.1.1, JUnit Jupiter 6.0.3, Mockito 5.23.0, REST Assured 6.0.0 e H2 2.4.240. O cache local offline foi preparado pela etapa Implementation. A execução com acesso a sockets locais permite as travas do Gradle e as chamadas HTTP em loopback.

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `GRADLE_USER_HOME=/tmp/yourmenu-gradle.eJdbMX ./gradlew test integrationTest --offline --no-daemon` | BUILD SUCCESSFUL | As duas tarefas executaram e produziram relatórios XML e HTML. |
| `GRADLE_USER_HOME=/tmp/yourmenu-gradle.eJdbMX ./gradlew test integrationTest dependencyInsight --dependency mockito-core --configuration testRuntimeClasspath --offline --no-daemon --rerun-tasks` | BUILD SUCCESSFUL, 7 tarefas executadas | `build/test-results/test/`: 21 testes, 7 classes. `build/test-results/integrationTest/`: 7 testes, 2 classes. Zero falhas, erros e casos ignorados nas duas suítes. Relatórios HTML em `build/reports/tests/`. Mockito 5.23.0 confirmado no runtime. |

Para repetir com o cache normal do Gradle e JDK 25, execute `./gradlew test integrationTest` em `customer-service`.

## Bloqueios

Não se aplica. As duas suítes passaram.
