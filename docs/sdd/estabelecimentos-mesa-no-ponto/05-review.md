# Review

- Revisão 1
- Entradas. [Plan 1](01-plan.md), [Arch 1](02-arch.md), [Implementation 2](03-implementation.md), [Tests 2](04-tests.md) e [controle com base registrada](00-execucao.md).
- Veredito **Aprovado**

## Verificação de escopo e aceite

| Critério | Evidência no código | Evidência nos testes ou verificação aplicável | Resultado |
| --- | --- | --- | --- |
| CA-01, CA-02 | Página institucional e rotas Angular por slug e ocupação | RouterTestingHarness e Chrome headless renderizaram a página institucional, o Bistrô Central, o login da cozinha para visitante e o estado de endereço indisponível. GET direto em admin e mesa devolveu a SPA. | Passou |
| CA-03, CA-04 | Sessões e consultas scoping por estabelecimento, restrição do telefone no PostgreSQL | Integração de isolamento e execução pelo proxy Angular. Mesma mesa 7 e mesmo telefone aceitos em dois restaurantes, duplicidade interna recusada em ambos, consulta cruzada de comanda recusada e acesso cruzado de equipe recusado. | Passou |
| CA-05 | Tópicos v2 e DLT, validação e persistência do UUID no fluxo da cozinha | KitchenDispatchIT comprovou a rejeição do vínculo incompatível na DLT. Na demonstração, cada fila continha somente o pedido local, com transições até entrega refletida no pedido. | Passou |
| CA-06 | Fechamento, purga e baixa com predicados e transações locais | Integrações e demonstração real A/B. Fechamento de A revogou acesso do cliente A. B seguiu acessível. Baixa repetida de A preservou a resposta original. | Passou |
| CA-07 | V6 e V2 acrescentam o vínculo sem atribuição implícita | Testes de migração V5–V6 e de atribuição controlada e inspeção das migrações aditivas. Registros desconhecidos permanecem preservados sob raiz sem UUID e fora das consultas escopadas. | Passou |
| CA-08 | Compose, script e dados exclusivos da demonstração | bash scripts/demo-local.sh iniciou bancos e broker de um projeto novo, provisionou quatro tópicos, aplicou migrações, semeou os dois estabelecimentos e iniciou a SPA. Percurso real pelo proxy da SPA e Chrome headless validaram a demonstração. | Passou |
| CA-09 | Configurações SpringDoc separadas e paths contextualizados | Swagger UI e JSON reais responderam HTTP 200 em 8081 e 8082 no perfil autorizado. Inspecionados paths, escopos e códigos, inclusive 201 na abertura, ingresso e criação de pedido, 202 no envio e 200/401 nas rotas privadas da cozinha. | Passou |

A inspeção do escopo tomou como referência a árvore de trabalho anterior registrada no controle, o patch e o arquivo de não rastreados em `/tmp/mesa-no-ponto-base.oLb0fh`, o inventário do Arch e as atribuições das etapas. A revisão confrontou as mudanças em Angular, Java, SQL, Kafka, Compose, guias e testes com os respectivos papéis. Não houve mudança de produto ou de testes por Review.

## Verificações executadas

| Comando ou inspeção | Resultado | Evidência |
| --- | --- | --- |
| git diff --check | Passou | Sem erros de espaços no diff rastreado |
| Relatórios Gradle e Vitest de Tests 2 | Passou | 30 testes unitários Java, 5 integrações PostgreSQL/Kafka, 7 testes Angular |
| bash scripts/demo-local.sh | Passou | Script subiu a demonstração nova e aplicou as migrações e o seed |
| Chrome headless e GETs de rotas profundas | Passou | Títulos renderizados e fallback da SPA verificados |
| Roteiro HTTP real pelo proxy em 4200 | Passou | Quatro contas de equipe, dois clientes, dois pedidos, filas e entregas separadas, bloqueios cruzados, purga de A, preservação de B e baixa idempotente |
| Swagger UI e JSON de pedidos e cozinha | Passou | Documentação publicada nos dois serviços com códigos de resposta conferidos |
| Encerramento local | Passou | Processos e contêineres dedicados encerrados. Os três volumes descartáveis criados nesta revisão foram removidos, deixando a primeira execução da demo disponível para nova carga limpa. |

## Achados e correção

Nenhuma correção obrigatória. A divergência entre o sufixo padrão do Kafka e o tópico DLT provisionado, observada em Tests 1, foi corrigida em Implementation 2 e revalidada em Tests 2.
