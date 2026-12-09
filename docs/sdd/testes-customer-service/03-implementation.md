# Implementation

- Revisão 1
- Entradas [Plan, revisão 2](01-plan.md) e [Arch, revisão 2](02-arch.md), confirmadas e liberadas no [controle](00-execucao.md).
- Status **Concluído**

## Código entregue

| Arquivo | Alteração | Atividade e critério |
| --- | --- | --- |
| Não se aplica. A análise estática encontrou os fluxos previstos já implementados e nenhuma falha de produção comprovada nos arquivos autorizados. | O fluxo de atualização mantém os campos omitidos ao combinar o patch com o registro salvo. A consulta de duplicidade exclui o próprio identificador e uma entrada sem telefone não encontra registro com telefone nulo, pois a coluna é obrigatória. Atualização e exclusão obtêm o registro antes de gravar ou excluir e lançam `CustomerNotFoundException` quando a busca não encontra o UUID. | AT-01, AT-02, CA-04 |

As entradas da API estão em `CustomerController`. A lógica passa pelos casos de uso, pelo mapeamento de `CustomerDomain` e pelo gateway JPA. A validação da API e os efeitos reais em persistência serão exercitados na etapa Tests. Os testes existentes cobrem cadastro, consultas e parte do gateway. Atualização e exclusão ainda precisam de cenários unitários dedicados e o esboço de integração não contém cenários.

## Verificações executadas

| Comando | Resultado | Evidência |
| --- | --- | --- |
| `GRADLE_USER_HOME=/tmp/yourmenu-gradle.eJdbMX ./gradlew build -x test -x compileTestJava --offline --no-daemon` em `customer-service` | Sucesso com Java 25.0.3 e Gradle Wrapper 9.8.1. | `BUILD SUCCESSFUL in 10s`, 5 tarefas executadas. `compileJava`, `processResources`, `resolveMainClassName`, `bootJar` e `jar` produziram os artefatos em `customer-service/build/libs/`. |

A primeira tentativa encontrou o diretório padrão do Gradle em modo somente leitura. O build usou uma cópia local da distribuição 9.8.1 e do cache de módulos em `/tmp/yourmenu-gradle.eJdbMX`, com permissão concedida para o Gradle abrir seu socket local de controle de locks. O wrapper operou em modo offline.

## Bloqueios e informações para Tests

Não há bloqueio em Implementation. Use os contratos aprovados do Arch r2, em particular o PATCH que preserva os dados omitidos, a rejeição por telefone de outro cliente, e a resposta 404 para UUID ausente. Se uma suíte reproduzir falha de produção, encaminhe o cenário e a evidência ao Orquestrador. O diretório temporário do Gradle já contém a distribuição e os módulos copiados para reutilização.
