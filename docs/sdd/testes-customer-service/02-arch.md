# Arch

- Revisão 2
- Plan de entrada — [01-plan.md](01-plan.md), revisão 2 confirmada. Base e transições em [00-execucao.md](00-execucao.md).
- Status **Confirmado**

A revisão 1 propôs PostgreSQL 16 descartável com conexão fornecida por variáveis de ambiente e aguardou confirmação. A solicitação de H2 invalidou essa proposta. O histórico da transição está no controle da execução.

## Stack e decisões

- Manter Java 25, Gradle Wrapper 9.8.1, Spring Boot 4.1.1, Spring MVC e Spring Data JPA/Hibernate. Usar JUnit Jupiter e Mockito nas versões gerenciadas pelo Spring Boot e REST Assured 6.0.0 nas chamadas HTTP. Registrar as versões efetivamente resolvidas junto da execução.
- Usar H2 2.4.240 em memória, já disponível nas dependências de teste gerenciadas pelo Spring Boot, com o driver e o dialeto H2 explícitos no perfil `integration`. Cada contexto terá uma URL `jdbc:h2:mem:yourmenu-${random.uuid}` própria. A integração roda localmente sem provisionamento de banco externo.
- Separar `test` para unidades sem contexto Spring e `integrationTest` para testes HTTP e de inicialização, com filtros mutuamente exclusivos no mesmo source set de teste. As duas tarefas são executáveis no diretório `customer-service` pelo Gradle Wrapper.
- Gerar o esquema no H2 a partir dos mapeamentos reais do Hibernate com `create-drop` e desabilitar Flyway nesse perfil, pois o projeto ainda não tem migrações SQL. O PostgreSQL 16 permanece como banco do serviço em execução normal. A cobertura integrada verifica o comportamento comum da API e da persistência JPA. Particularidades do dialeto PostgreSQL ficam fora desses cenários.

## Componentes e fluxos

O cliente REST Assured usa uma especificação por teste com URL de loopback e porta atribuída por `@SpringBootTest(webEnvironment = RANDOM_PORT)`. O Spring MVC faz desserialização e validação, a camada de casos de uso aplica as regras de existência e duplicidade e o gateway JPA acessa o H2 em memória. O tratamento de exceções do MVC produz a resposta de erro. Os testes usam os endpoints existentes para criar fixtures e reler os registros após cada operação relevante.

Os cenários usam dados determinísticos, rodam sem paralelismo dentro da suíte e começam com a tabela de clientes limpa. A limpeza usa o repositório real no banco em memória para remover registros entre cenários. Uma URL distinta por contexto isola execuções e o encerramento do contexto descarta o esquema. As transações dos repositórios Spring Data ocorrem no servidor, fora da transação do método de teste. A API rejeita validações antes da gravação e a restrição de unicidade do banco protege a persistência. Verificar a preservação dos registros por leitura HTTP posterior a cada escrita rejeitada.

## Contratos e persistência

| Operação | Entrada | Resultado esperado |
| --- | --- | --- |
| `POST /customers` | JSON com `firstName`, `lastName`, `phone` válido e `dateOfBirth` em ISO local | 201 com cliente incluindo `customerId` UUID. Entrada inválida ou telefone duplicado retorna 400. |
| `GET /customers/{id}` | UUID | 200 com `customerId`, `firstName`, `lastName`, `phone` e `dateOfBirth`. UUID válido sem registro retorna 404. |
| `GET /customers` | Sem parâmetros | 200 com lista JSON, inclusive vazia. Não há ordenação garantida. |
| `GET /customers/findByName` | Parâmetro `name` | 200 com lista de correspondências por trecho do primeiro nome, sem distinção de maiúsculas e minúsculas. Sem correspondência, lista vazia. |
| `PATCH /customers/{id}` | UUID e JSON com campos a alterar | 200 com dados atualizados, preservando os campos omitidos. Payload inválido ou telefone de outro cliente retorna 400. UUID válido sem registro retorna 404. |
| `DELETE /customers/{id}` | UUID | 204 sem corpo. UUID válido sem registro retorna 404. |

Usar o formato de erro existente com `title`, `status`, `message`, `fieldsError` e `timeStamp`. Para validação de campos, verificar o campo identificado na resposta sem depender da redação localizada. O valor de telefone é armazenado como recebido no contrato atual. A verificação de duplicidade cobre a reutilização do mesmo valor. A tabela `tb_customer` no esquema padrão tem chave UUID, nomes obrigatórios em varchar, nascimento obrigatório em date e telefone obrigatório em varchar(20) com unicidade. A constraint de unicidade sustenta o índice utilizado em consultas de telefone. A busca parcial segue o método derivado atual do JPA.

## Inventário de arquivos

Caminhos relativos à raiz do YourMenu. Em alterações condicionais, registrar o comportamento observado que justifica a mudança antes de editar. Se o defeito exigir arquivo ou mudança de contrato fora da proposta, retornar ao Orquestrador para reabrir Arch.

| Caminho | Operação | Responsabilidade | Executor | Atividades e critérios |
| --- | --- | --- | --- | --- |
| `customer-service/build.gradle` | Alterar | Somente configuração de testes, filtros da tarefa unitária, tarefa `integrationTest`, manutenção do H2 no classpath de teste | Tests | AT-03, AT-04, AT-05, CA-01, CA-05 |
| `customer-service/src/test/resources/application.yml` | Remover | Transferir a configuração H2 genérica para o perfil explícito de integração depois de migrar o teste de inicialização | Tests | AT-04, AT-05, CA-02, CA-03, CA-05 |
| `customer-service/src/test/resources/application-integration.yml` | Criar | URL e dialeto H2, credenciais locais da instância em memória, `create-drop` e Flyway desativado | Tests | AT-04, AT-05, CA-02, CA-03, CA-05 |
| `customer-service/src/test/java/com/br/yourmenu/YourmenuApplicationTests.java` | Alterar | Preservar a verificação de inicialização com perfil de integração e porta aleatória | Tests | AT-04, AT-05, CA-05 |
| `customer-service/src/test/java/com/br/yourmenu/integration/CustomerControllerIT.java` | Alterar | Completar o esboço existente com cenários HTTP e H2 | Tests | AT-04, AT-05, CA-02, CA-03, CA-04, CA-05 |
| `customer-service/src/test/java/com/br/yourmenu/core/usecase/UpdateCustomerUseCaseTest.java` | Criar | Testar atualização, conflito e inexistência | Tests | AT-03, CA-01, CA-04 |
| `customer-service/src/test/java/com/br/yourmenu/core/usecase/DeleteCustomerUseCaseTest.java` | Criar | Testar exclusão e inexistência | Tests | AT-03, CA-01, CA-04 |
| `customer-service/src/test/java/com/br/yourmenu/core/usecase/InsertCustomerUseCaseTest.java` | Alterar | Completar rejeição por telefone duplicado e usar Mockito direto | Tests | AT-03, CA-01, CA-04 |
| `customer-service/src/test/java/com/br/yourmenu/core/usecase/FindAllUseCaseTest.java` | Alterar se necessário | Assegurar lista populada e vazia com gateway simulado, sem iniciar Spring | Tests | AT-03, CA-01 |
| `customer-service/src/test/java/com/br/yourmenu/core/usecase/FindCustomerByFirstNameUseCaseTest.java` | Alterar se necessário | Assegurar correspondência, ausência e delegação com gateway simulado, sem iniciar Spring | Tests | AT-03, CA-01 |
| `customer-service/src/test/java/com/br/yourmenu/core/usecase/FindCustomerByIdUseCaseTest.java` | Alterar se necessário | Assegurar cliente encontrado e inexistência com gateway simulado, sem iniciar Spring | Tests | AT-03, CA-01 |
| `customer-service/src/test/java/com/br/yourmenu/dataprovider/database/gateway/CustomerGatewayImplTest.java` | Alterar | Acrescentar verificação do merge parcial e da inexistência sem mutação do repositório | Tests | AT-03, CA-01, CA-04 |
| `customer-service/src/main/java/com/br/yourmenu/core/usecase/UpdateCustomerUseCase.java` | Alterar se necessário | Ajustar guarda de duplicidade se a verificação de telefone ausente impedir a atualização parcial no cenário reproduzido | Implementation | AT-02, CA-04 |
| `customer-service/src/main/java/com/br/yourmenu/dataprovider/database/gateway/CustomerGatewayImpl.java` | Alterar se necessário | Corrigir merge ou operação do repositório em caso de falha demonstrada no fluxo de atualização ou exclusão | Implementation | AT-02, CA-04 |
| `docs/sdd/testes-customer-service/03-implementation.md` | Criar | Inventário da análise, correções ou justificativa de ausência e resultado de build | Implementation | AT-01, AT-02, CA-04 |
| `docs/sdd/testes-customer-service/04-tests.md` | Criar | Registrar casos, ambiente, comandos e resultados por suíte | Tests | AT-03, AT-04, AT-05, CA-01 a CA-05 |
| `docs/sdd/testes-customer-service/05-review.md` | Criar | Verificar cobertura, evidências e revisões entregues | Review | AT-05, CA-01 a CA-05 |

Saídas geradas pelo Gradle no `customer-service` incluem `build/libs/` para o build de Implementation e `build/test-results/{test,integrationTest}/` e `build/reports/tests/{test,integrationTest}/` para execução por Tests. Review inspeciona esses resultados ou reproduz as tarefas quando o ambiente estiver disponível.

## Cenários unitários previstos

| Cenário | Unidade e condição | Resultado esperado | Critério |
| --- | --- | --- | --- |
| TU-01 | Inserção com telefone livre | Retorna o cliente salvo e verifica os dados enviados para gravação | CA-01 |
| TU-02 | Inserção com telefone existente | Lança `CustomerAlreadyExistsException` e não salva | CA-01 |
| TU-03 | Consulta por ID existente ou ausente | Devolve o cliente encontrado ou propaga `CustomerNotFoundException` conforme o caso | CA-01 |
| TU-04 | Listagem com e sem registros | Devolve a lista populada ou vazia | CA-01 |
| TU-05 | Busca com e sem correspondências | Passa o termo ao gateway e devolve as correspondências ou lista vazia | CA-01 |
| TU-06 | Atualização com telefone livre ou omitido | Delega o patch ao gateway e devolve o cliente atualizado | CA-01 |
| TU-07 | Atualização com telefone de outro cliente | Lança `CustomerAlreadyExistsException` e não chama a atualização | CA-01 |
| TU-08 | Exclusão de cliente existente ou inexistente | Delega com o UUID correto e propaga `CustomerNotFoundException` quando ausente | CA-01 |
| TU-09 | Gateway recebe patch de cliente existente | Persiste e devolve dados novos, mantendo os campos omitidos e o UUID | CA-01 |
| TU-10 | Gateway tenta atualizar ou excluir UUID ausente | Lança `CustomerNotFoundException` e não chama `save` ou `delete` | CA-01 |
| TU-11 | Caso de uso Update recebe inexistência do gateway | Propaga `CustomerNotFoundException` | CA-01 |

## Verificações complementares de aceite

| Critério | Verificação | Executor | Ambiente | Evidência esperada |
| --- | --- | --- | --- | --- |
| CA-01 | AT-01, AT-03. Unidades de casos de uso e gateway, TU-01 a TU-11 | Tests, Review inspeciona | JDK 25, Mockito, Gradle `test` | Assertivas sobre resultados, exceções, delegações e ausência de mutações rejeitadas |
| CA-02 | AT-01, AT-04. Cadastrar, consultar por ID, listar, buscar com e sem correspondência, aplicar patch e excluir pela API | Tests, Review inspeciona ou reproduz | Spring Boot em porta aleatória e H2 em memória | Status e JSON conferidos, campos omitidos preservados após patch e 404 após exclusão |
| CA-03 | AT-01, AT-04. Validar cadastro incompleto, telefone inválido, duplicidade em POST e PATCH, e consulta, patch e exclusão de UUID ausente | Tests, Review inspeciona ou reproduz | Mesmo ambiente isolado de CA-02 | HTTP 400 ou 404 conforme o contrato. Reconsultas por ID ou listagem demonstram que os registros envolvidos continuam iguais |
| CA-04 | AT-01, AT-02, AT-03, AT-04. Inspecionar produção, compilar sem testes e registrar correções comprovadas ou ausência delas. Exercitar toda correção aplicada com regressão | Implementation no build, Tests na regressão, Review na evidência | `./gradlew build -x test -x compileTestJava` em Implementation, suítes em Tests | Build aprovado, descrição antes/depois de defeitos e cenário rastreável, ou justificativa da ausência de correção |
| CA-05 | AT-05. Executar `./gradlew test` e `./gradlew integrationTest` no diretório `customer-service` | Tests, Review inspeciona ou reproduz | JDK 25, Gradle Wrapper, H2 em memória | Relatórios XML com quantidades positivas, sem falhas nem casos exigidos ignorados, comandos, versões efetivas e resultado por suíte |

Para reproduzir, executar `./gradlew test integrationTest` no diretório `customer-service` com JDK 25. As classes de integração ativam o perfil `integration`, que fornece toda a configuração de persistência. No teste de inicialização ou na suíte HTTP, conferir pelo metadata da conexão que a URL usa `jdbc:h2:mem:` e que o produto do banco é H2. Registrar essa evidência junto aos relatórios das duas tarefas.

## Perguntas e decisões

| Pergunta ao usuário | Resposta | Decisão ou pendência |
| --- | --- | --- |
| Você confirma a revisão 2 da arquitetura, com tarefas Gradle separadas e a integração da API usando H2 em memória? | “confirmo” | Proposta da revisão 2 confirmada. |

## Confirmação do usuário

Em 9 de dezembro de 2026, o usuário respondeu “confirmo” nesta conversa à pergunta de validação da revisão 2 registrada acima.
