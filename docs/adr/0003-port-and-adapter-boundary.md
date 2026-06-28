# ADR-0003: Port를 경계(Boundary)로 사용하고 Adapter를 통해 외부 세계와 통신한다

- 상태: Accepted
- 날짜: 2026-06-24
- 결정자: Sei Kim
- 버전: v2

---

# 1. 배경

TOMAS는 AI 기반 주식 매매 프로그램이다.

시스템은 다양한 외부 시스템과 통신한다.

- 증권사 API
- OpenAI API
- Database
- Redis
- File Storage
- PDF Generator
- Email
- Discord
- Scheduler
- CLI
- Event
- Kafka
- RabbitMQ
- MCP Agent

또한 향후 다음과 같은 변화가 발생할 수 있다.

- Toss → KIS 증권사 변경
- OpenAI → Claude 변경
- PostgreSQL → Oracle 변경
- PostgreSQL → DB2 변경
- Redis → 다른 Cache 기술 변경
- Spring Event → Kafka 변경
- Kafka → RabbitMQ 변경
- Discord → Telegram 추가
- REST API 추가
- CLI 추가
- Batch 추가
- MCP Agent 추가

이러한 외부 기술은 언제든 변경될 수 있으며, 비즈니스 로직이 외부 기술에 직접 의존하게 되면 변경 비용이 매우 커진다.

따라서 내부 비즈니스(Application, Domain)를 외부 기술로부터 보호할 수 있는 명확한 경계(Boundary)가 필요하다.

---

# 2. 결정

TOMAS는 헥사고날 아키텍처(Hexagonal Architecture)를 적용한다.

내부 세계(Application, Domain)와 외부 세계(Outside World)를 Port를 통해 연결한다.

외부 세계와의 실제 통신은 Adapter가 담당한다.

Application Service는 구현체가 아닌 Port에만 의존한다.

이를 통해 다음 원칙을 유지한다.

- Dependency Inversion Principle(DIP)
- Persistence Ignorance
- Technology Independence
- Low Coupling
- High Cohesion

---

# 3. Inside World와 Outside World

TOMAS는 시스템을 크게 두 영역으로 구분한다.

```text
Outside World

REST API
Scheduler
CLI

Database
Redis

Toss API
KIS API

OpenAI
Claude

Spring Event
Kafka
RabbitMQ

Email
Discord

PDF
S3

        ↑
      Adapter

=========================
          Port
=========================

Application
Domain

Inside World
```

Inside World는 비즈니스 규칙을 담당한다.

Outside World는 기술 구현을 담당한다.

Port는 두 영역을 연결하는 경계(Boundary)이다.

---

# 4. Port의 역할

Port는 내부 세계가 외부 세계에 요구하는 기능을 정의하는 계약(Contract)이다.

Port는 다음을 알지 못한다.

- 어떤 증권사를 사용하는가
- 어떤 Database를 사용하는가
- 어떤 Event Broker를 사용하는가
- 어떤 AI를 사용하는가

Port는 단지 필요한 기능만 정의한다.

예시

```java
public interface AccountPort {

	AccountResult getAccount(GetAccountCommand command);

}
```

Port는 다음과 같은 기능을 정의할 뿐이다.

> "계좌를 조회할 수 있는 기능이 필요하다."

---

# 5. Port In

Port In은 시스템이 외부에 제공하는 기능(UseCase)을 정의한다.

즉,

> "사용자가 시스템에게 무엇을 요청할 수 있는가"

를 표현한다.

예시는 다음과 같다.

```text
GetStockAccountUseCase

BuyStockUseCase

SellStockUseCase

CancelOrderUseCase

CreateTradeReportUseCase

AnalyzeMarketUseCase
```

Port In은 하나의 UseCase를 하나의 인터페이스로 정의하는 것을 원칙으로 한다.

예시

```java
public interface BuyStockUseCase {

	BuyStockResult buy(BuyStockCommand command);

}
```

---

# 6. Port In 설계 원칙

Port In은 행위(Action) 중심으로 설계한다.

좋은 예

```text
BuyStockUseCase

SellStockUseCase

GetAccountUseCase

CreateReportUseCase

AnalyzeMarketUseCase
```

권장하지 않는 예

```text
TradingUseCase

StockUseCase

BrokerUseCase
```

Port In은 하나의 유스케이스를 표현해야 한다.

즉,

> 하나의 Port In은 하나의 행위를 의미한다.

이는 Adapter In이 어떤 방식으로 호출되더라도 동일한 UseCase를 재사용할 수 있도록 하기 위함이다.

예를 들어 다음 Adapter In은 모두 동일한 UseCase를 호출할 수 있다.

```text
REST Controller
        ↓

CLI
        ↓

Scheduler
        ↓

Discord Bot
        ↓

MCP Agent
        ↓

BuyStockUseCase
```

---

# 7. Port Out

Port Out은 내부 세계가 외부 세계에 요구하는 기능을 정의한다.

즉,

> "Application Service가 외부 기술에게 무엇을 요청하는가"

를 표현한다.

예시는 다음과 같다.

```text
AccountPort

OrderPort

BrokerAuthPort

AiAnalysisPort

NotificationPort

FileStoragePort

EventPublisherPort

StockOrderPersistencePort
```

Port Out은 기술이 아닌 기능을 표현한다.

좋은 예

```text
AccountPort

OrderPort

NotificationPort
```

좋지 않은 예

```text
TossPort

KafkaPort

JpaPort

RedisPort
```

Port는 특정 기술명을 포함하지 않는다.

---

# 8. Port Out 설계 원칙

Port Out은 하나의 기술이 아니라 하나의 능력(Capability)을 표현한다.

예를 들어 토큰 저장 기능은 다음과 같이 설계하지 않는다.

```text
SaveBrokerAccessTokenPort
```

왜냐하면 실제로는 저장뿐 아니라 조회도 필요하기 때문이다.

권장 구조

```java
public interface BrokerAccessTokenPersistencePort {

	Optional<BrokerAccessToken> findValidToken(
		BrokerType brokerType
	);

	BrokerAccessToken save(
		BrokerAccessToken accessToken
	);

}
```

마찬가지로 인증 기능 역시 다음과 같이 확장 가능한 형태로 정의한다.

```java
public interface BrokerAuthPort {

	BrokerAccessToken issueAccessToken(
		BrokerType brokerType
	);

}
```

Port Out은 구현 기술보다 비즈니스가 필요로 하는 능력을 표현해야 한다.

---

# 9. Adapter의 역할

Adapter는 Port의 실제 구현체이다.

Adapter는 내부 세계와 외부 세계를 연결한다.

Port는 계약을 정의하고,

Adapter는 계약을 구현한다.

예시

```text
AccountPort
        ↑

TossAccountAdapter

KisAccountAdapter

MockAccountAdapter
```

Application Service는 구현체를 알지 못한다.

구현체 변경은 Adapter 교체만으로 가능하다.

---

# 10. Adapter In

Adapter In은 외부 요청을 내부 UseCase 호출로 변환한다.

대표적인 Adapter In은 다음과 같다.

```text
REST Controller

CLI

Scheduler

Batch

Discord Bot

Kafka Consumer

RabbitMQ Consumer

Spring Event Listener

MCP Agent
```

흐름은 다음과 같다.

```text
User
      ↓

Adapter In
      ↓

Port In
      ↓

Application Service
      ↓

Domain
```

Adapter In은 비즈니스 로직을 구현하지 않는다.

입력값을 검증하고,

적절한 UseCase를 호출하는 역할만 수행한다.

# 11. Adapter Out

Adapter Out은 내부 세계가 외부 시스템과 통신할 수 있도록 Port를 구현하는 계층이다.

즉,

> "Application Service가 필요로 하는 기능을 외부 기술을 이용하여 구현하는 계층"

이다.

대표적인 Adapter Out은 다음과 같다.

```text
TossAccountAdapter

TossOrderAdapter

KisAccountAdapter

OpenAiAnalysisAdapter

DiscordNotificationAdapter

S3FileStorageAdapter

StockOrderPersistenceAdapter

SpringEventPublisherAdapter

KafkaEventPublisherAdapter
```

흐름은 다음과 같다.

```text
Application Service
        ↓

Port Out
        ↓

Adapter Out
        ↓

External System
```

Adapter Out은 외부 기술에 의존하지만,

Application과 Domain은 Adapter Out의 구현을 알지 못한다.

---

# 12. Application Service는 구현체를 직접 참조하지 않는다

Application Service는 외부 구현체를 직접 참조하지 않는다.

다음 구조는 금지한다.

```java

@UseCase
public class BuyStockService {

	private final TossClient tossClient;

}
```

또는

```java

@UseCase
public class BuyStockService {

	private final KafkaTemplate<String, Object> kafkaTemplate;

}
```

또는

```java

@UseCase
public class BuyStockService {

	private final StockOrderJpaRepository repository;

}
```

문제점은 다음과 같다.

- 외부 기술에 강하게 결합된다.
- Mock 테스트가 어렵다.
- 기술 변경 시 Service를 수정해야 한다.
- 변경이 비즈니스 로직까지 전파된다.

Application Service는 Port에만 의존한다.

```java

@UseCase
public class BuyStockService {

	private final OrderPort orderPort;
	private final StockOrderPersistencePort persistencePort;
	private final EventPublisherPort eventPublisherPort;

}
```

이를 통해 의존성 역전 원칙(DIP)을 적용한다.

---

# 13. Database 역시 Outside World이다

TOMAS는 Database를 내부 시스템으로 간주하지 않는다.

Database도 외부 시스템이다.

다음 기술은 모두 Outside World에 속한다.

```text
PostgreSQL

Oracle

DB2

MySQL

MongoDB

Redis
```

Application과 Domain은 Database의 존재를 알지 못해야 한다.

Database는 Adapter Out을 통해서만 접근한다.

---

# 14. Persistence는 Adapter Out이다

Persistence 역시 외부 기술이다.

Application Service가 Repository를 직접 사용하는 것은 금지한다.

잘못된 구조

```text
BuyStockService
        ↓
JpaRepository
```

권장 구조

```text
BuyStockService
        ↓

StockOrderPersistencePort
        ↓

StockOrderPersistenceAdapter
        ↓

JpaRepository
        ↓

Database
```

Persistence Adapter는 Entity와 Domain 사이의 변환도 담당한다.

---

# 15. Entity는 Domain이 아니다

Domain 객체와 JPA Entity는 동일하지 않다.

```text
Domain
        ↓

Mapper

        ↓

Entity
        ↓

JpaRepository
        ↓

Database
```

예시

```java
public class StockOrder {
}
```

```java

@Entity
@Table(name = "TB_STOCK_ORDER")
public class StockOrderEntity {
}
```

JPA Annotation은 Domain에 존재하지 않는다.

Domain은 Persistence 기술을 몰라야 한다.

---

# 16. Event는 Fact이다

Event 자체는 Port도 Adapter도 아니다.

Event는 이미 발생한 사실(Fact)을 표현하는 메시지(Message)이다.

예시

```text
StockOrderCompletedEvent

TradeReportCreatedEvent

AiAnalysisCompletedEvent
```

```java
public record StockOrderCompletedEvent(
	String orderId,
	String stockCode
) {
}
```

Event는 Command가 아니라 과거에 발생한 사실을 표현한다.

---

# 17. Event Infrastructure는 Outside World이다

Event를 전달하는 기술은 Outside World이다.

대표적인 기술은 다음과 같다.

```text
Spring Event

Kafka

RabbitMQ

Redis Stream

AWS SQS
```

구조는 다음과 같다.

```text
Outside World

Kafka
RabbitMQ
Spring Event

        ↑

Adapter Out

==================
EventPublisherPort
==================

Application
Domain
```

---

# 18. 이벤트 발행은 Port를 통해 수행한다

Application Service가 이벤트 기술을 직접 사용하는 것은 금지한다.

잘못된 구조

```java
private final ApplicationEventPublisher publisher;
```

```java
private final KafkaTemplate<String, Object> kafkaTemplate;
```

권장 구조

```java
public interface EventPublisherPort {

	void publish(Object event);

}
```

```java

@UseCase
public class BuyStockService {

	private final EventPublisherPort eventPublisherPort;

}
```

Spring Event Publisher와 Kafka Producer는 모두 Adapter Out이다.

---

# 19. Event Listener와 Consumer는 Adapter In이다

Event를 수신하는 컴포넌트는 Adapter In이다.

예시

```text
Spring Event
      ↓
TradeReportEventListener
      ↓
CreateTradeReportUseCase
```

```text
Kafka
      ↓
OrderCompletedConsumer
      ↓
CreateTradeReportUseCase
```

대표적인 Adapter In

```text
Spring Event Listener

Kafka Consumer

RabbitMQ Consumer
```

---

# 20. Event를 통한 모듈 간 통신

후속 처리는 Event를 통해 수행한다.

잘못된 구조

```text
BuyStockService
        ↓
TradeReportService
        ↓
NotificationService
```

권장 구조

```text
BuyStockService
        ↓

StockOrderCompletedEvent

        ↓

TradeReportEventListener
        ↓

CreateTradeReportUseCase
```

```text
StockOrderCompletedEvent
        ↓

NotificationEventListener
        ↓

SendNotificationUseCase
```

이를 통해 Trading 모듈은 Reporting 모듈에 직접 의존하지 않는다.

---

# 21. 전체 호출 흐름

TOMAS의 표준 호출 흐름은 다음과 같다.

```text
[Adapter In]

REST Controller
Scheduler
CLI
Discord Bot

        ↓

[Port In]

BuyStockUseCase

        ↓

[Application Service]

BuyStockService

        ↓

[Port Out]

OrderPort

BrokerAuthPort

StockOrderPersistencePort

EventPublisherPort

        ↓

[Adapter Out]

TossOrderAdapter

TossAuthAdapter

StockOrderPersistenceAdapter

SpringEventPublisherAdapter

        ↓

[External System]

Toss Open API

Database

Spring Event
```

---

# 22. 권장 패키지 구조

```text
domain
├── model
├── service
└── event

application
├── port
│   ├── in
│   └── out
├── command
├── result
└── service

adapter
├── in
│   ├── api
│   ├── cli
│   ├── scheduler
│   └── event
└── out
    ├── broker
    ├── persistence
    ├── ai
    ├── notification
    ├── storage
    └── event
```

---

# 23. 기대 효과

이 구조를 통해 다음 효과를 기대한다.

- 외부 기술 변경 영향 최소화
- 의존성 역전 원칙 적용
- 테스트 용이성 향상
- Mock Adapter 작성 용이
- 비즈니스 로직 보호
- 모듈 간 결합도 감소
- Event 기반 후속 처리 지원
- Database 변경 영향 최소화
- MSA 전환 시 경계 재사용 가능

---

# 24. 핵심 원칙

```text
1. Port는 Boundary이다.

2. Adapter는 Outside World이다.

3. Port In은 하나의 UseCase를 표현한다.

4. Port Out은 하나의 Capability를 표현한다.

5. Adapter In은 외부 요청을 내부 UseCase로 변환한다.

6. Adapter Out은 외부 기술을 구현한다.

7. Database는 Outside World이다.

8. Persistence는 Adapter Out이다.

9. Entity는 Domain이 아니다.

10. Event는 Fact이다.

11. Event Infrastructure는 Outside World이다.

12. Event Publisher는 Port를 통해 발행한다.

13. Spring Event Publisher와 Kafka Producer는 Adapter Out이다.

14. Event Listener와 Kafka Consumer는 Adapter In이다.

15. 모듈 간 후속 처리는 Event를 우선 사용한다.

16. Application Service는 구현체가 아닌 Port에만 의존한다.
```

---

# 25. 명명 규칙 (Naming Convention)

TOMAS는 아키텍처의 일관성과 가독성을 유지하기 위해 Port, Adapter 및 주요 계층의 명명 규칙을 정의한다.

모든 개발자는 아래 규칙을 따른다.

---

## 25.1 Port In

Port In은 시스템이 외부에 제공하는 하나의 **UseCase**를 의미한다.

따라서 클래스명은 다음 규칙을 따른다.

```text
○○UseCase
```

예시

```text
GetStockAccountUseCase

BuyStockUseCase

SellStockUseCase

CancelOrderUseCase

CreateTradeReportUseCase

AnalyzeMarketUseCase

IssueBrokerAccessTokenUseCase
```

Port In은 하나의 행위(Action)를 표현해야 한다.

다음과 같은 이름은 사용하지 않는다.

```text
StockUseCase

TradingUseCase

BrokerUseCase
```

---

## 25.2 Application Service

Application Service는 Port In을 구현하는 클래스이다.

명명 규칙은 다음과 같다.

```text
○○Service
```

예시

```text
GetStockAccountService

BuyStockService

SellStockService

CreateTradeReportService

AnalyzeMarketService
```

Application Service는 하나의 UseCase를 구현하는 것을 원칙으로 한다.

---

## 25.3 Port Out

Port Out은 외부 시스템이 제공하는 기술이 아니라,

내부 세계가 필요로 하는 하나의 **Capability(능력)** 를 표현한다.

명명 규칙은 다음과 같다.

```text
○○Port

○○PersistencePort
```

예시

```text
AccountPort

OrderPort

BrokerAuthPort

AiAnalysisPort

NotificationPort

FileStoragePort

EventPublisherPort

BrokerAccessTokenPersistencePort

StockOrderPersistencePort
```

다음과 같은 기술 중심 이름은 사용하지 않는다.

```text
TossPort

KafkaPort

JpaPort

RedisPort

MySqlPort
```

Port는 구현 기술이 아니라 **비즈니스가 요구하는 기능**을 표현해야 한다.

---

## 25.4 Adapter In

Adapter In은 외부 요청을 내부 UseCase 호출로 변환하는 계층이다.

명명 규칙은 다음과 같다.

```text
○○Controller

○○Scheduler

○○Listener

○○Consumer

○○Command
```

예시

```text
TradingController

DailyMarketScheduler

TradeReportEventListener

OrderCompletedConsumer

AccountCommand
```

Adapter In은 비즈니스 로직을 포함하지 않는다.

---

## 25.5 Adapter Out

Adapter Out은 Port Out의 구현체이다.

명명 규칙은 다음과 같다.

```text
○○Adapter
```

예시

```text
TossAccountAdapter

KisAccountAdapter

MockAccountAdapter

OpenAiAnalysisAdapter

ClaudeAnalysisAdapter

DiscordNotificationAdapter

S3FileStorageAdapter

SpringEventPublisherAdapter

KafkaEventPublisherAdapter

StockOrderPersistenceAdapter
```

Adapter 이름에는 사용하는 외부 기술을 명시하는 것을 권장한다.

이를 통해 구현체를 쉽게 구분할 수 있다.

---

## 25.6 Client

외부 API와 직접 HTTP 통신하는 객체는 Client로 명명한다.

명명 규칙은 다음과 같다.

```text
○○Client
```

예시

```text
TossAuthClient

TossAccountClient

TossOrderClient

OpenAiClient

DiscordWebhookClient
```

Client는 Adapter 내부에서만 사용한다.

Application Service는 Client를 직접 참조하지 않는다.

---

## 25.7 Persistence

Persistence Adapter 내부 구성 요소의 명명 규칙은 다음과 같다.

```text
○○Entity

○○JpaRepository

○○Mapper
```

예시

```text
StockOrderEntity

BrokerAccessTokenEntity

StockOrderJpaRepository

BrokerAccessTokenJpaRepository

StockOrderMapper
```

Entity는 Domain 객체와 분리한다.

---

## 25.8 Event

Event는 이미 발생한 사실(Fact)을 표현한다.

명명 규칙은 다음과 같다.

```text
○○CompletedEvent

○○CreatedEvent

○○RequestedEvent

○○FailedEvent

○○PublishedEvent
```

예시

```text
StockOrderCompletedEvent

TradeReportCreatedEvent

MarketAnalysisCompletedEvent

NotificationSentEvent

AiAnalysisCompletedEvent
```

Event 이름은 **과거형(Past Tense)** 으로 작성한다.

다음과 같은 이름은 사용하지 않는다.

```text
CreateReportEvent

BuyStockEvent

SendNotificationEvent
```

---

## 25.9 Command / Result

UseCase의 입력과 출력은 Command와 Result 객체를 사용한다.

명명 규칙은 다음과 같다.

```text
○○Command

○○Result
```

예시

```text
BuyStockCommand

SellStockCommand

GetStockAccountCommand

BuyStockResult

PortfolioResult

TradeReportResult
```

---

## 25.10 패키지 구조

각 계층은 다음 구조를 따른다.

```text
domain
├── model
├── service
└── event

application
├── command
├── result
├── service
└── port
    ├── in
    └── out

adapter
├── in
│   ├── api
│   ├── scheduler
│   ├── cli
│   └── event
└── out
    ├── broker
    ├── persistence
    ├── ai
    ├── notification
    ├── storage
    └── event
```

---

## 25.11 명명 규칙 요약

| 계층                  | 접미사                                                          | 예시                                            |
|---------------------|--------------------------------------------------------------|-----------------------------------------------|
| Port In             | `UseCase`                                                    | `BuyStockUseCase`                             |
| Application Service | `Service`                                                    | `BuyStockService`                             |
| Port Out            | `Port`, `PersistencePort`                                    | `OrderPort`, `StockOrderPersistencePort`      |
| Adapter In          | `Controller`, `Scheduler`, `Listener`, `Consumer`, `Command` | `TradingController`, `OrderCompletedConsumer` |
| Adapter Out         | `Adapter`                                                    | `TossAccountAdapter`                          |
| Client              | `Client`                                                     | `TossAuthClient`                              |
| Entity              | `Entity`                                                     | `StockOrderEntity`                            |
| Repository          | `JpaRepository`                                              | `StockOrderJpaRepository`                     |
| Mapper              | `Mapper`                                                     | `StockOrderMapper`                            |
| Event               | `CompletedEvent`, `CreatedEvent`, `FailedEvent`              | `StockOrderCompletedEvent`                    |
| Input DTO           | `Command`                                                    | `BuyStockCommand`                             |
| Output DTO          | `Result`                                                     | `BuyStockResult`                              |

---

## 25.12 핵심 원칙

```text
1. Port In은 하나의 UseCase를 표현한다.

2. Port Out은 하나의 Capability를 표현한다.

3. Adapter는 Port의 구현체이다.

4. Adapter 이름에는 구현 기술을 명시한다.

5. Event는 이미 발생한 사실을 의미하는 과거형으로 작성한다.

6. Application Service는 하나의 UseCase만 구현한다.

7. Client는 Adapter 내부에서만 사용한다.

8. Domain은 외부 기술을 알지 못한다.

9. 모든 명명 규칙은 역할(Role)이 이름에서 드러나도록 작성한다.
```

---

# 26. 결론

TOMAS는 내부 세계(Application, Domain)를 외부 기술로부터 보호하기 위해 Port를 경계(Boundary)로 사용한다.

Port는 내부 세계가 정의한 계약이며, Adapter는 해당 계약의 구현체 역할을 수행한다.

Port In은 시스템이 제공하는 하나의 UseCase를 정의한다.

Port Out은 외부 시스템에 필요한 하나의 Capability를 정의한다.

Adapter In은 외부 요청을 내부 UseCase 호출로 변환한다.

Adapter Out은 Port를 구현하여 외부 기술과 통신한다.

Database, Redis, Event Infrastructure, Broker API, AI API는 모두 Outside World로 취급한다.

이러한 구조를 통해 TOMAS는 기술 변화로부터 핵심 비즈니스 로직을 보호하고, 높은 확장성과 유지보수성을 확보한다.

