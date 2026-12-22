# Mesa no Ponto

Cardápio digital por estabelecimento, com pedidos vinculados à mesa, painel da cozinha e baixa administrativa de pagamentos externos.

## Demonstração local

Use Docker Compose, Java 25, Node.js 24 e npm 11. Na raiz, execute:

```bash
bash scripts/demo-local.sh
```

O script usa o projeto exclusivo `mesa-no-ponto-demo`, com PostgreSQL em 15433 e 15434 e Kafka em 19093. Os aplicativos usam as portas locais 8081, 8082 e 4200. Se uma dessas portas estiver ocupada, encerre o processo local correspondente antes de repetir o comando.

| Estabelecimento | Cardápio | Administração | Cozinha |
| --- | --- | --- | --- |
| Bistrô Central | [Cardápio](http://localhost:4200/bistro-central) | `bistro-admin` | `bistro-cozinha` |
| Pátio Verde | [Cardápio](http://localhost:4200/patio-verde) | `patio-admin` | `patio-cozinha` |

Use a senha fictícia `MesaDemo2026!` nas quatro contas, pelo caminho `/{slug}/equipe`. A [página institucional](http://localhost:4200/) apresenta o produto.

1. Em perfis separados do navegador, entre como administrador de cada restaurante, abra a mesa 7 e copie os dois links de ingresso.
2. Abra os links em outro perfil ou janela privada. Use o mesmo telefone fictício nos dois restaurantes. Cada cadastro deve criar uma comanda distinta. Repetir o número no mesmo estabelecimento deve gerar conflito.
3. Crie e envie um pedido real em cada cardápio. Entre como cozinha em perfis separados e confirme que cada fila contém apenas o pedido local. Marque os itens em preparo, prontos e entregues.
4. Tente usar o código de ocupação e o número da comanda do Bistrô nas rotas do Pátio. A consulta deve falhar. Uma sessão da equipe de um restaurante não autoriza acesso ao outro.
5. Feche a mesa do Bistrô após a confirmação das entregas. O acesso do cadastro original deve ser revogado. Consulte a comanda pelo número e registre a baixa integral. Repita a confirmação para verificar que o registro original é mantido. Confira que o atendimento do Pátio continua intacto.

Interrompa o script com Ctrl+C. Para parar as dependências, use `docker compose -p mesa-no-ponto-demo -f compose.demo.yml down`. Acrescente `-v` somente para apagar os volumes exclusivos da demonstração e recriar os dados na próxima execução.

| API local | Swagger UI | OpenAPI |
| --- | --- | --- |
| Pedidos | [Swagger UI](http://localhost:8081/swagger-ui.html) | [JSON](http://localhost:8081/v3/api-docs) |
| Cozinha | [Swagger UI](http://localhost:8082/swagger-ui.html) | [JSON](http://localhost:8082/v3/api-docs) |

[Operação, Kafka e migração](order-service/README.md)
