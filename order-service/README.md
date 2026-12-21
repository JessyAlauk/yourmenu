# Order Service

The backend uses Java 25, PostgreSQL 16 and Kafka 4.2.1. It runs on port 8081.
Start the existing Customer Service on port 8080 before opening a tab.

## Run locally

From the repository root, start the dedicated database and Kafka broker.

```sh
docker compose up -d order-db order-kafka
docker compose exec -T order-db pg_isready -d db_yourmenu_order
docker compose exec -T order-kafka /opt/kafka/bin/kafka-topics.sh \
  --bootstrap-server order-kafka:29092 --create --if-not-exists \
  --topic yourmenu.order-submitted.v1 --partitions 3 --replication-factor 1 \
  --config min.insync.replicas=1
```

Run the application from this directory.

```sh
./gradlew bootRun
```

| Variable | Local default |
| --- | --- |
| `ORDER_DB_URL` | `jdbc:postgresql://localhost:5433/db_yourmenu_order` |
| `ORDER_DB_USER` | `order_user` |
| `ORDER_DB_PASSWORD` | `order_local` |
| `CUSTOMER_SERVICE_BASE_URL` | `http://localhost:8080` |
| `KAFKA_BOOTSTRAP_SERVERS` | `localhost:9092` |
| `ORDER_SUBMITTED_TOPIC` | `yourmenu.order-submitted.v1` |
| `KITCHEN_CONSUMER_GROUP` | `order-service-kitchen-v1` |
| `OUTBOX_RELAY_ENABLED` | `true` |
| `OUTBOX_RELAY_INTERVAL_MS` | `1000` |

The Kafka topic must be provisioned before events can reach the kitchen. Flyway applies the migrations, and Hibernate validates the schema at startup.

## Order flow

1. Call `POST /tabs` with `{"customerId":"<registered UUID>","tableNumber":12}`.
2. Call `GET /menu-items` and select a returned `menuItemId`.
3. Call `POST /tabs/{tabId}/orders` with
   `{"items":[{"menuItemId":"<catalog UUID>","quantity":2}]}`.
4. Call `POST /orders/{orderId}/submit`. A 202 response means the order and its
   outbox event were committed. Orders that include alcohol require a customer
   aged 18 or older.
5. Call `GET /kitchen/orders` to see orders the Kafka consumer has processed.
6. Call `PATCH /orders/{orderId}/items/{orderItemId}/status` with
   `{"status":"PREPARING"}`, then `PREPARED`, then `DELIVERED` for each line.
   Delivering the last line closes the order and leaves the tab ready for more orders.

Use `GET /tabs/{tabId}` or `GET /orders/{orderId}` to check progress.

## Testes

No diretório `order-service`, execute os unitários com `./gradlew test`. O teste de integração HTTP e persistência usa H2 em memória e pode ser executado sem Kafka:

```sh
./gradlew integrationTest --tests '*OrderFlowIT'
```

Para executar também as integrações de mensageria, inicie um broker Kafka 4.2.1 exclusivo. Com o Compose, execute na raiz do repositório:

```sh
docker compose --profile order-test up -d order-test-kafka
docker compose --profile order-test exec -T order-test-kafka \
  /opt/kafka/bin/kafka-broker-api-versions.sh --bootstrap-server localhost:19092
```

Na pasta `order-service`, execute as duas suítes:

```sh
export ORDER_TEST_KAFKA_BOOTSTRAP_SERVERS=localhost:19092
./gradlew clean test integrationTest
```

Uma instância Kafka 4.2.1 dedicada também pode ser usada pela mesma variável. A criação automática de tópicos deve estar desabilitada. Os testes isolam tópicos e grupos por cenário. O banco é H2 2.4.240 em memória, as migrações Flyway da aplicação são aplicadas e o serviço de cadastro é simulado por HTTP em loopback. Os relatórios XML ficam em `build/test-results/test/` e `build/test-results/integrationTest/`.

Ao concluir, remova o broker iniciado para a suíte pela raiz:

```sh
docker compose --profile order-test rm -s -f order-test-kafka
```
