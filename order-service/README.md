# Mesa no Ponto | Operação

O order-service é responsável pela identidade dos estabelecimentos, autenticação, cardápio, ocupação, comandas e baixa. O kitchen-service recebe apenas o UUID do estabelecimento e os dados operacionais para preparo. Use o [ambiente isolado de demonstração](../README.md) para executar com dois restaurantes locais.

## HTTP e implantação

A API de pedidos usa `/establishments/{slug}`. A SPA usa `/api/establishments/{slug}`; o proxy retira apenas o prefixo `/api`, preservando o restante do caminho. Sirva `frontend/dist/frontend/browser` com fallback para `index.html` nas rotas do navegador. Deixe Swagger e a API interna da cozinha fora do proxy público.

O slug é minúsculo, imutável e único. Existem consultas públicas de estabelecimento, cardápio publicado e disponibilidade de ocupação. As demais leituras e as mutações exigem os papéis descritos no Swagger. Um identificador de outro estabelecimento produz 404 nas consultas a recursos. Usuários sem sessão local recebem 401. Usuários com perfil incompatível no mesmo contexto recebem 403.

A origem usa o cookie de equipe `JSESSIONID` e cookies separados `YOURMENU_CUSTOMER_{slug}` para clientes. Mutações exigem `GET /establishments/{slug}/csrf` e o cabeçalho `X-XSRF-TOKEN` com o valor do cookie `XSRF-TOKEN`. Renove o token após ingresso, login ou logout. Ao coexistirem as duas identidades, `/session` e `/logout` aceitam `profile=CUSTOMER` ou `profile=STAFF` para selecionar a identidade do contexto. O logout encerra só a identidade selecionada.

Exemplos de caminhos diretos, com IDs fictícios:

| Ator | Operação |
| --- | --- |
| Público | `GET /establishments/bistro-central/menu-items` |
| Administrador | `POST /establishments/bistro-central/occupancies` com `{"tableNumber":7}` |
| Cliente | `POST /establishments/bistro-central/occupancies/{occupancyId}/customers` |
| Cliente | `POST /establishments/bistro-central/tabs/{tabId}/orders` e `POST /establishments/bistro-central/orders/{orderId}/submit` |
| Administrador | `POST /establishments/bistro-central/admin/menu-items` com `{"name":"Limonada","alcoholic":false,"unitPrice":"8.50","available":true}` |
| Cozinha | `GET /establishments/bistro-central/kitchen/orders` e `PATCH /establishments/bistro-central/orders/{orderId}/items/{itemId}/status` |
| Administrador | `PUT /establishments/bistro-central/occupancies/{occupancyId}/closure` |
| Administrador | `PUT /establishments/bistro-central/admin/tabs/{tabNumber}/payment` |

As chamadas privadas à cozinha usam `/internal/establishments/{establishmentId}/kitchen/orders` e o PATCH relativo `/{orderId}/items/{itemId}/status`. Configure o mesmo `KITCHEN_SERVICE_BEARER` nos dois serviços por meio do gerenciador de segredos. Use TLS fora de loopback e mantenha o endereço de cozinha privado. Use `ORDER_SECURE_COOKIES=true` na origem HTTPS.

Ative `SPRING_PROFILES_ACTIVE=api-docs` antes de `./gradlew bootRun` em cada serviço local autorizado. [Swagger de pedidos](http://localhost:8081/swagger-ui.html), [JSON de pedidos](http://localhost:8081/v3/api-docs), [Swagger da cozinha](http://localhost:8082/swagger-ui.html), [JSON da cozinha](http://localhost:8082/v3/api-docs).

## Corte e mensagens

1. Faça backup dos dois bancos. Suspenda ingressos e envios. Drene pedidos encaminhados no fluxo anterior e confirme que não há `QUEUED`, `IN_KITCHEN` nem outboxes pendentes em ambos os serviços. Registre os offsets v1 e mantenha tópicos antigos para histórico.
2. Crie os tópicos vazios `yourmenu.kitchen.order-submitted.v2`, `yourmenu.kitchen.order-progress.v2` e os respectivos sufixos `.DLT`. Configure as DLTs com o mesmo número de partições dos tópicos de origem e ACLs de produção e consumo quando disponíveis. Ajuste as variáveis de tópicos e endereço do broker de forma consistente nos dois serviços.
3. Aplique V6 em pedidos e V2 em cozinha. Suba os consumidores v2, confira um pedido fictício até fechamento e baixa, depois reabra ingressos.
4. Após o primeiro envio v2, corrija e reprocesse pelo fluxo novo em caso de necessidade. Mantenha os consumidores antigos desligados para essa fila.

Os eventos v2 usam `orderId` como chave e carregam `establishmentId`. O retorno é cumulativo por revisão. Um evento incompatível vai à DLT após confirmação de publicação. Uma falha transitória mantém retry. Registros conflitantes precisam de investigação antes de reprocessar. O fechamento usa a entrega refletida em pedidos, que pode chegar depois da atualização na fila.

## Legado sem titularidade e contas

As migrações preservam dados anteriores sem atribuir estabelecimento a ocupações, catálogo, temporários, contas e pedidos da cozinha de origem desconhecida. Eles permanecem invisíveis nas APIs escopadas. Expire as sessões antigas no corte e solicite nova autenticação. O operador deve identificar e registrar a titularidade de cada conjunto antes de qualquer atribuição.

1. Em cópia de conferência, reúna uma lista explícita e revisada de UUIDs de ocupações completas, catálogo, contas e pedidos da cozinha relacionados. Compare itens de pedidos e o catálogo referenciado. Confira que nenhum vínculo aponta para outro estabelecimento. Verifique conflitos de mesa, telefone e conta pelo novo escopo.
2. No PostgreSQL de pedidos, inicie uma transação, bloqueie as linhas conferidas e atualize `establishment_id` primeiro nas ocupações e depois em seus cadastros temporários, no catálogo e nas contas. Use predicados com IDs parametrizados e `establishment_id IS NULL`. Valide as contagens e os vínculos antes do commit. A ocupação completa preserva suas comandas, pedidos, itens, totais e baixas. Faça rollback se houver diferença.
3. No PostgreSQL da cozinha, em transação própria, atribua somente pedidos confirmados da lista ao mesmo estabelecimento. Verifique a correspondência dos UUIDs e confirme os dois lados antes de reabrir. Atribuição em bancos separados exige a janela de corte para impedir que os dados sejam visíveis parcialmente.
4. Compare contagens, totais e estados após commit. Confirme acesso apenas pelo estabelecimento correto e ausência dos registros de titularidade ainda desconhecida. A baixa continua bloqueada quando o total legado é indeterminado.

Para provisionar uma conta nova, obtenha o hash local com `./gradlew -q staffPasswordHash` no order-service, enviando a senha por entrada padrão sem eco. Grave `staff_id, username, password_hash, role, establishment_id, active` na tabela `tb_staff_account` por SQL parametrizado em conta de banco autorizada. O seed de demonstração fica fora do Flyway e é executado somente pelo script com `docker compose exec` no banco dedicado.
