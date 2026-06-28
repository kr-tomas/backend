# ADR-0005: Event Driven Architecture와 Event Publisher 구조를 채택한다

- 상태: Accepted
- 날짜: 2026-06-24
- 결정자: Sei Kim
- 버전: v1

---

# 1. 배경

TOMAS는 주문 완료 이후 다양한 후속 처리가 발생한다.

예시

- 거래 리포트 생성
- Discord 알림 전송
- 이메일 발송
- 통계 적재
- AI 평가 수행
- 다음 거래 계획 수립

직접 호출 방식은 모듈 간 결합도를 증가시킨다.

---

# 2. 결정

TOMAS는 Event Driven Architecture를 채택한다.

후속 처리는 Event를 통해 수행한다.

---

# 3. Event는 Fact이다

Event는 Port도 Adapter도 아니다.

Event는 이미 발생한 사실(Fact)을 표현한다.

예시

```java
public record StockOrderCompletedEvent(
	String orderId,
	String stockCode
) {
}
```

---

# 4. Event Infrastructure는 외부 세계이다

다음 기술들은 외부 세계이다.

```text
Spring Event
Kafka
RabbitMQ
Redis Stream
AWS SQS
```

---

# 5. 이벤트 발행은 Port를 통해 수행한다

```java
public interface EventPublisherPort {

	void publish(Object event);

}
```

Application Service

```java

@UseCase
public class BuyStockService {

	private final EventPublisherPort eventPublisherPort;

}
```

---

# 6. Producer는 Adapter Out이다

```text
BuyStockService
        ↓
EventPublisherPort
        ↓
SpringEventPublisherAdapter
        ↓
Spring Event
```

향후

```text
BuyStockService
        ↓
EventPublisherPort
        ↓
KafkaEventPublisherAdapter
        ↓
Kafka
```

구현체만 변경한다.

---

# 7. Consumer는 Adapter In이다

```text
Kafka
 ↓
OrderCompletedConsumer
 ↓
CreateTradeReportUseCase
```

```text
Spring Event
 ↓
TradeReportEventListener
 ↓
CreateTradeReportUseCase
```

---

# 8. Event를 통해 결합도를 낮춘다

잘못된 구조

```text
BuyStockService
 ↓
TradeReportService
 ↓
DiscordService
```

권장 구조

```text
BuyStockService
 ↓
StockOrderCompletedEvent
 ↓
TradeReportEventListener

StockOrderCompletedEvent
 ↓
DiscordNotificationEventListener
```

Trading은 Reporting이나 Notification을 알지 못한다.

---

# 9. 권장 패키지 구조

```text
domain
└── event

application
└── port
    └── out
        └── EventPublisherPort

adapter
├── in
│    └── event
│
└── out
     └── event
```

---

# 10. 기대 효과

- 모듈 간 결합도 감소
- 후속 처리 확장 용이
- 장애 격리
- 비동기 처리 가능
- Kafka 전환 용이

---

# 11. 핵심 원칙

```text
1. Event는 Fact이다.

2. Event 자체는 Port도 Adapter도 아니다.

3. Event Infrastructure는 외부 세계이다.

4. Event Publisher는 Adapter Out이다.

5. Event Consumer는 Adapter In이다.

6. 후속 처리는 Event를 우선 고려한다.

7. Event를 통해 모듈 간 결합도를 낮춘다.
```