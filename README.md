# Analise de Credito

Credit-analysis microservice of a loan-proposal system. It receives pending proposals from
[proposta-app](https://github.com/tmansonetto/proposta-app) through RabbitMQ, scores each one
with a set of rules (Strategy pattern), decides whether it is approved or denied, and publishes
the result back so that the other services can react.

> **Note:** this is a learning project. The credit rules that depend on external data (negative
> credit record, credit score, other loans) are **simulated with random values**, not real
> credit-bureau queries.

## Role in the system

```
Front-end (proposta-web) -> proposta-app --(proposta-pendente.ex)--> analisecredito
                                 ^                                         |
                                 |                                         | (proposta-concluida.ex)
                                 +------ proposta-concluida.ms-proposta <--+
                                                                           |
                                                notificacao <--------------+
                                      (proposta-concluida.ms-notificacao)
```

1. **proposta-app** saves a proposal and publishes it to the fanout exchange
   `proposta-pendente.ex`.
2. **analisecredito** (this service) consumes `proposta-pendente.ms-analise-credito`, analyses the
   proposal and sets `aprovada` (and `observacao` when it is denied).
3. The analysed proposal is published to the fanout exchange `proposta-concluida.ex`, which
   delivers it to:

| Queue | Consumer | Purpose |
|---|---|---|
| `proposta-concluida.ms-proposta` | proposta-app | Saves the result and pushes it to the front-end over WebSocket |
| `proposta-concluida.ms-notificacao` | notificacao | Notifies the user about the result |

The exchanges and queues are declared by `proposta-app` (`RabbitMQConfiguration`), so start it at
least once before running this service.

## How a proposal is analysed

Each rule implements `CalculoPonto` and returns points. The proposal is **approved when the total
is greater than 350**.

| Rule | Points | Notes |
|---|---|---|
| `NomeNegativadoImpl` (order 1) | 100 | Simulated (random). If the name is "negativado", the analysis stops and the proposal is denied |
| `PontuacaoScoreImpl` (order 2) | 0 / 150 / 250 / 300 | Simulated random score; a score of 200 or less stops the analysis and denies the proposal |
| `OutrosEmprestimosEmAndamentoImpl` | 0 / 80 | Simulated (random) "has other loans" check |
| `PrazoPagamentoInferiorDezAnosImpl` | 0 / 80 | 80 points when the term is shorter than 120 months |
| `RendaMaiorValorSolicitadoImpl` | 0 / 100 | 100 points when the income is greater than the requested amount |

A rule that cannot approve the proposal throws a `StrategyException`. The service catches it, sets
`aprovada = false` and stores the reason in `observacao` (for example
"Operação não permitida. Cliente ... com nome negativado").

## Tech stack

- Java 25
- Spring Boot 4.2.0 (`spring-boot-starter-rabbitmq`)
- RabbitMQ
- Jackson (JSON messages)
- Lombok
- Maven (wrapper included)

## Prerequisites

- JDK 25
- A running RabbitMQ. The easiest way is the `compose.yaml` of `proposta-app`, which also starts
  PostgreSQL:

```bash
cd ../proposta-app
docker compose up -d postgres rabbitmq
```

The RabbitMQ management UI is available at http://localhost:15672 (`guest` / `guest`).

## Configuration

`src/main/resources/application.properties`:

```properties
spring.rabbitmq.host=localhost
spring.rabbitmq.port=5672
spring.rabbitmq.username=guest
spring.rabbitmq.password=guest
spring.rabbitmq.connection-timeout=3000

rabbitmq.queue.proposta.pendente=proposta-pendente.ms-analise-credito
rabbitmq.propostaconcluida.exchange=proposta-concluida.ex

# A message that fails in the listener is not requeued (avoids an endless redelivery loop)
spring.rabbitmq.listener.simple.default-requeue-rejected=false
```

`guest/guest` only works against a local RabbitMQ. For any other environment, provide the
credentials through environment variables and never commit real secrets.

Because failed messages are not requeued, they are discarded or, when the queue has a dead-letter
exchange (as declared by `proposta-app` for the pending queue), moved to the dead-letter queue.

## Running

```bash
./mvnw spring-boot:run      # Linux / macOS
mvnw.cmd spring-boot:run    # Windows
```

Run the tests with:

```bash
./mvnw test
```

## Related projects

- [proposta-app](https://github.com/tmansonetto/proposta-app): proposal API. Publishes the pending
  proposals consumed here and receives the analysis result.
- [notificacao](https://github.com/tmansonetto/notificacao): notification microservice that is told
  about the analysis result.

## Author

Thiago Mansonetto - [github.com/tmansonetto](https://github.com/tmansonetto)
