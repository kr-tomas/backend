# ADR-0003: Port를 경계(Boundary)로 사용하고 Adapter를 통해 외부 세계와 통신한다

- 상태: Accepted
- 날짜: 2026-06-24
- 결정자: Sei Kim
- 버전: v1

---

# 1. 배경

TOMAS는 AI 기반 주식 매매 프로그램이다.

시스템은 다양한 외부 시스템과 통신한다.

- 증권사 API
- OpenAI API
- Database
- Redis
- PDF 생성 라이브러리
- 파일 저장소
- Email
- Discord
- Scheduler
- CLI
- Event
- Kafka

또한 향후 다음과 같은 변화가 발생할 수 있다.

- Toss → KIS 증권사 변경
- OpenAI → Claude 변경
- PostgreSQL → DB2 변경
- Redis → 다른 Cache 기술 변경
- Discord → Telegram 추가
- Kafka 도입
- REST API 추가
- MCP Agent 추가

외부 시스템은 지속적으로 변경될 수 있으며, 비즈니스 로직이 외부 기술에 의존하게 되면 유지보수성과 확장성이 저하된다.

따라서 내부 세계(Application, Domain)를 외부 세계로부터 보호하고 명확한 경계를 제공할 수 있는 구조가 필요하다.

---

# 2. 결정

TOMAS는 Port를 내부 세계와 외부 세계를 연결하는 경계(Boundary)로 사용한다.

외부 세계와의 통신은 Adapter를 통해 수행한다.

Application Service와 Domain은 외부 구현체를 직접 참조하지 않는다.

모든 외부 의존성은 Adapter를 통해 연결하며, Application Service는 Port 인터페이스에만 의존한다.

---

# 3. 내부 세계와 외부 세계

TOMAS는 내부 세계와 외부 세계를 명확하게 구분한다.

```text
Outside World

REST API
Scheduler
CLI
Kafka
Database
Redis
Toss API
KIS API
OpenAI

        ↑
      Adapter

=====================
        Port
=====================

Application
Domain

Inside World
```

Application과 Domain은 내부 세계를 구성한다.

Port는 내부 세계가 필요로 하는 기능을 정의하는 계약(Contract)이다.

Adapter는 Port를 구현하여 외부 시스템과 연결한다.

---

# 4. Port는 내부 세계가 정의한다

Port는 외부 시스템을 표현하지 않는다.

Port는 내부 세계가 필요로 하는 기능을 표현한다.

예를 들어 계좌 조회 기능은 다음과 같이 정의한다.

```java
public interface AccountPort {

    AccountResult getAccount(GetAccountCommand command);

}
```

Port는 다음 사실을 알지 못한다.

- Toss API
- KIS API
- Kiwoom API
- Mock 구현체

Port는 단지 다음을 표현한다.

> "계좌를 조회할 수 있는 기능이 필요하다."

---

# 5. Adapter는 외부 세계를 연결한다

Adapter는 Port를 구현하여 외부 시스템과 연결한다.

```java
public class TossAccountAdapter implements AccountPort {
}

public class KisAccountAdapter implements AccountPort {
}

public class MockAccountAdapter implements AccountPort {
}
```

Application Service는 구현체를 알 필요가 없다.

구현체 변경은 Adapter 교체만으로 가능하다.

---

# 6. Adapter In

Adapter In은 외부 요청을 내부 유스케이스 호출로 변환한다.

대표적인 Adapter In은 다음과 같다.

```text
REST Controller
CLI
Scheduler
Batch
Kafka Consumer
Discord Bot
Event Listener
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

---

# 7. Adapter Out

Adapter Out은 내부 세계가 외부 시스템과 통신할 수 있도록 구현체를 제공한다.

대표적인 Adapter Out은 다음과 같다.

```text
Toss API
KIS API
OpenAI
Database
Redis
S3
Discord
Email
PDF Generator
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

---

# 8. Application Service는 구현체를 직접 참조하지 않는다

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

    private final StockOrderJpaRepository repository;

}
```

문제점은 다음과 같다.

- 외부 기술에 강하게 결합된다.
- Mock 테스트가 어려워진다.
- 기술 변경 시 Service 수정이 필요하다.
- 외부 시스템 변경이 비즈니스 로직에 전파된다.

---

# 9. Port를 통한 의존성 역전

올바른 구조는 다음과 같다.

```java
@UseCase
public class BuyStockService {

    private final OrderPort orderPort;
    private final StockOrderPersistencePort persistencePort;

}
```

Application Service는 Port에만 의존한다.

실제 구현은 Adapter가 담당한다.

```text
BuyStockService
 ↓
OrderPort
 ↑
TossOrderAdapter

BuyStockService
 ↓
StockOrderPersistencePort
 ↑
StockOrderPersistenceAdapter
```

이를 통해 의존성 역전 원칙(DIP)을 적용한다.

---

# 10. Database 역시 외부 세계이다

TOMAS는 Database를 내부 시스템으로 간주하지 않는다.

Database도 외부 시스템(External System)이다.

다음 기술들은 모두 외부 세계에 속한다.

```text
PostgreSQL
MySQL
Oracle
DB2
MongoDB
Redis
```

Application과 Domain은 Database의 존재를 몰라야 한다.

---

# 11. Persistence는 Adapter Out이다

Application Service가 Repository를 직접 사용하는 구조는 금지한다.

잘못된 예:

```java
@UseCase
public class BuyStockService {

    private final StockOrderJpaRepository repository;

}
```

올바른 구조:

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

Persistence 계층 역시 Adapter Out으로 취급한다.

---

# 12. Entity는 Domain이 아니다

JPA Entity와 Domain 객체는 동일하지 않다.

```text
StockOrder (Domain)
      ↑↓
StockOrderEntity
      ↓
JpaRepository
      ↓
Database
```

Domain 객체는 순수 Java 객체로 유지한다.

```java
public class StockOrder {
}
```

JPA Annotation은 Adapter Out 내부 Entity에 위치한다.

```java
@Entity
@Table(name = "TB_STOCK_ORDER")
public class StockOrderEntity {
}
```

Domain은 JPA를 몰라야 한다.

---

# 13. Adapter In은 계속 추가될 수 있다

동일한 UseCase를 여러 Adapter In이 호출할 수 있다.

```text
REST API
      ↓
CLI
      ↓
Scheduler
      ↓
Discord Bot
      ↓
MCP Agent
      ↓
GetAccountUseCase
      ↓
GetAccountService
```

비즈니스 로직은 수정하지 않고 새로운 진입점을 추가할 수 있다.

---

# 14. Adapter Out은 계속 추가될 수 있다

동일한 Port를 여러 Adapter가 구현할 수 있다.

```text
AccountPort
 ↑
TossAccountAdapter

 ↑
KisAccountAdapter

 ↑
KiwoomAccountAdapter

 ↑
MockAccountAdapter
```

이를 통해 증권사 변경 및 테스트가 쉬워진다.

---

# 15. Port는 Boundary이다

Port는 내부 세계와 외부 세계를 연결하는 경계(Boundary)이다.

Port는 내부 세계에 속한다.

Adapter는 외부 세계에 속한다.

```text
Outside World

REST API
Scheduler
CLI

Toss API
OpenAI

PostgreSQL
Redis

S3
Discord
Email

       ↑
     Adapter

=====================
        Port
=====================

Application
Domain

Inside World
```

Port를 통해 내부 세계는 외부 기술로부터 보호된다.

---

# 16. 기대 효과

이 구조를 통해 다음 효과를 기대한다.

- 외부 시스템 변경 영향 최소화
- 의존성 역전 원칙 적용
- 테스트 용이성 향상
- Mock 구현체 작성 용이
- 비즈니스 로직 보호
- 장애 전파 최소화
- Adapter 확장 용이
- Database 변경 영향 최소화
- MSA 전환 시 경계 재활용 가능

---

# 17. 결론

TOMAS는 내부 세계(Application, Domain)를 외부 기술로부터 보호하기 위해 Port를 경계(Boundary)로 사용한다.

Port는 내부 세계가 정의한 계약이며, Adapter는 해당 계약의 구현체 역할을 수행한다.

Adapter In은 외부 요청을 내부 유스케이스 호출로 변환한다.

Adapter Out은 내부 세계와 외부 시스템을 연결한다.

Database 역시 외부 시스템으로 취급하며, Persistence는 Adapter Out으로 관리한다.

핵심 원칙은 다음과 같다.

```text
1. Application Service는 구현체가 아닌 Port에 의존한다.

2. Port는 내부 세계가 정의한다.

3. Adapter는 Port를 구현한다.

4. Adapter In은 외부 요청을 내부 세계로 전달한다.

5. Adapter Out은 내부 세계와 외부 시스템을 연결한다.

6. Database 역시 외부 시스템이다.

7. Persistence는 Adapter Out이다.

8. Entity는 Domain이 아니다.

9. Port는 Boundary이며 Adapter는 Outside World에 속한다.

10. Domain과 Application은 외부 기술로부터 격리된다.
```

# 13. Event는 무엇인가

Event 자체는 Port도 Adapter도 아니다.

Event는 단순한 메시지(Message)이며 이미 발생한 사실(Fact)을 표현한다.

예를 들면 다음과 같다.

- 주문 완료
- AI 분석 완료
- 리포트 생성 완료

예시

```java
public record StockOrderCompletedEvent(
        String orderId,
        String stockCode
) {
}
```

Event는 Command가 아니라 과거에 발생한 사실을 표현한다.

---

# 14. Event Infrastructure는 외부 세계이다

이벤트 자체는 Domain 또는 Application 내부에 존재할 수 있다.

그러나 Event를 전달하는 기술은 외부 세계로 취급한다.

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

===================
EventPublisherPort
===================

Application
Domain
```

---

# 15. 이벤트 발행은 Port를 통해 수행한다

Application Service가 Spring Event나 Kafka 구현체를 직접 사용하는 것은 금지한다.

잘못된 예

```java
@UseCase
public class BuyStockService {

    private final ApplicationEventPublisher publisher;

}
```

또는

```java
@UseCase
public class BuyStockService {

    private final KafkaTemplate<String, Object> kafkaTemplate;

}
```

올바른 구조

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

Application Service는 이벤트 기술을 알지 못한다.

---

# 16. Spring Event와 Kafka Producer는 Adapter Out이다

Spring Event 구조

```text
BuyStockService
      ↓
EventPublisherPort
      ↓
SpringEventPublisherAdapter
      ↓
ApplicationEventPublisher
      ↓
Spring Event
```

예시

```java
@Component
public class SpringEventPublisherAdapter
        implements EventPublisherPort {

    private final ApplicationEventPublisher publisher;

    @Override
    public void publish(final Object event) {
        publisher.publishEvent(event);
    }

}
```

Kafka 구조

```text
BuyStockService
      ↓
EventPublisherPort
      ↓
KafkaEventPublisherAdapter
      ↓
Kafka
```

Spring Event Publisher와 Kafka Producer는 모두 Adapter Out으로 취급한다.

---

# 17. Event Listener와 Kafka Consumer는 Adapter In이다

Spring Event

```text
Spring Event
      ↓
TradeReportEventListener
      ↓
CreateTradeReportUseCase
```

Kafka

```text
Kafka
      ↓
OrderCompletedConsumer
      ↓
CreateTradeReportUseCase
```

따라서 다음 요소들은 모두 Adapter In이다.

```text
Event Listener
Kafka Consumer
RabbitMQ Consumer
```

---

# 18. Event 관련 권장 패키지 구조

```text
domain
└── event
    └── StockOrderCompletedEvent

application
├── port
│   └── out
│       └── EventPublisherPort
│
└── service

adapter
├── in
│   └── event
│       ├── TradeReportEventListener
│       └── OrderCompletedConsumer
│
└── out
    └── event
        ├── SpringEventPublisherAdapter
        ├── KafkaEventPublisherAdapter
        └── RabbitMqEventPublisherAdapter
```

---

# 19. Event를 통해 도메인 간 결합도를 낮춘다

주문 완료 후 리포트 생성, 통계 집계, 알림 전송 등의 후속 작업은 직접 호출하지 않는다.

잘못된 구조

```text
BuyStockService
      ↓
CreateTradeReportService
      ↓
SendDiscordNotificationService
```

올바른 구조

```text
BuyStockService
      ↓
StockOrderCompletedEvent
      ↓
TradeReportEventListener
      ↓
CreateTradeReportUseCase

StockOrderCompletedEvent
      ↓
DiscordNotificationEventListener
      ↓
SendNotificationUseCase
```

이를 통해 Trading 모듈은 Reporting 모듈이나 Notification 모듈에 직접 의존하지 않는다.

---

# 20. 핵심 원칙 추가

기존 원칙에 다음 원칙을 추가한다.

```text
11. Event 자체는 Port도 Adapter도 아닌 메시지(Fact)이다.

12. Event Infrastructure(Spring Event, Kafka, RabbitMQ)는 외부 세계이다.

13. 이벤트 발행은 EventPublisherPort를 통해 수행한다.

14. Spring Event Publisher와 Kafka Producer는 Adapter Out이다.

15. Event Listener와 Kafka Consumer는 Adapter In이다.

16. 이벤트를 통한 후속 처리를 우선 고려한다.

17. Application Service는 Event 기술 구현체를 직접 참조하지 않는다.

18. Event를 통해 모듈 간 결합도를 낮춘다.
```