# ADR-0002: TOMAS 모듈 간 통신 및 외부 시스템 연동 규칙

- 상태: Accepted
- 날짜: 2026-06-24
- 결정자: Sei Kim
- 버전: v1

---

## 1. 배경

TOMAS는 AI 기반 주식 매매 프로그램이다.

시스템은 다음 모듈로 구성된다.

```text
kr.ai.tomas
├── trading
├── analysis
├── reporting
├── common
└── TomasApplication
```

TOMAS는 하나의 Spring Boot 애플리케이션으로 실행되지만, 내부적으로는 모듈 간 경계를 명확히 유지해야 한다.

특히 다음 통신 방식에 대한 규칙이 필요하다.

- 다른 모듈 기능 호출
- 외부 API 호출
- DB 접근
- 파일 저장
- PDF 및 이미지 변환
- 알림 전송
- 이벤트 기반 후속 처리

---

## 2. 결정

TOMAS는 다음 원칙을 따른다.

```text
1. 모듈 간 통신은 Public API 또는 Event를 사용한다.
2. 다른 모듈의 내부 Service, Entity, Repository, Client를 직접 참조하지 않는다.
3. 외부 API 호출은 Adapter Out에서 처리한다.
4. DB 접근도 Adapter Out에서 처리한다.
5. Application Service는 Port 인터페이스에만 의존한다.
6. 모듈 경계는 Spring Modulith 테스트로 검증한다.
```

---

## 3. 모듈 간 통신 방식

모듈 간 통신 방식은 두 가지로 구분한다.

```text
동기 호출: Public UseCase 사용
비동기 후속 처리: Event 사용
```

---

## 4. 동기 호출 규칙

즉시 결과가 필요한 경우에는 다른 모듈의 Public UseCase를 호출한다.

예를 들어 Trading 모듈에서 AI 분석 결과가 반드시 필요하다면 Analysis 모듈은 다음 Public API를 제공한다.

```text
analysis.application.port.in.AnalyzeStockUseCase
analysis.application.command.AnalyzeStockCommand
analysis.application.result.AnalysisResult
```

예시:

```java
public interface AnalyzeStockUseCase {

	AnalysisResult analyze(AnalyzeStockCommand command);
}
```

구현체는 모듈 내부에 둔다.

```java

@UseCase
class AnalyzeStockService implements AnalyzeStockUseCase {

	@Override
	public AnalysisResult analyze(final AnalyzeStockCommand command) {
		return null;
	}
}
```

다른 모듈은 `AnalyzeStockService`가 아니라 `AnalyzeStockUseCase`만 참조한다.

---

## 5. 직접 참조 금지 예시

잘못된 예시는 다음과 같다.

```java

@UseCase
public class BuyStockService {

	private final AnalyzeStockService analyzeStockService;
	private final TradeReportService tradeReportService;
}
```

문제점은 다음과 같다.

- Trading이 Analysis 내부 구현체에 의존한다.
- Trading이 Reporting 내부 구현체에 의존한다.
- 모듈 내부 변경이 다른 모듈에 전파된다.
- Spring Modulith 모듈 검증 실패 가능성이 높다.

---

## 6. 이벤트 기반 통신 규칙

주문 완료 후 리포트 생성, 알림 전송, 통계 적재는 후속 처리다.

따라서 Trading 모듈은 Reporting 모듈을 직접 호출하지 않고 이벤트를 발행한다.

```java
public record StockOrderCompletedEvent(
	String orderId,
	String stockCode,
	String stockName,
	String orderSide,
	BigDecimal quantity,
	BigDecimal price,
	LocalDateTime completedAt
) {
}
```

흐름은 다음과 같다.

```text
BuyStockService
    ↓
증권사 주문 요청
    ↓
주문 결과 저장
    ↓
StockOrderCompletedEvent 발행
    ↓
Reporting 이벤트 리스너 수신
    ↓
매매 리포트 생성
    ↓
PDF 변환
    ↓
파일 저장
    ↓
사용자 전송
```

---

## 7. 이벤트 처리 원칙

이벤트는 다음 원칙을 따른다.

```text
1. 이벤트 이름은 과거 사실을 표현한다.
2. 이벤트에는 다른 모듈의 Entity를 포함하지 않는다.
3. 이벤트 Payload는 필요한 최소 정보만 포함한다.
4. 이벤트 리스너는 멱등성을 고려한다.
5. 리포트 생성 실패가 주문 성공을 롤백하지 않는다.
6. 중복 이벤트 수신 시 중복 리포트가 생성되지 않아야 한다.
```

---

## 8. 외부 API 호출 방식

외부 API 호출은 반드시 Adapter Out에서 처리한다.

Application Service는 외부 Client를 직접 호출하지 않는다.

잘못된 예시는 다음과 같다.

```java

@UseCase
public class BuyStockService {

	private final TossClient tossClient;
}
```

올바른 흐름은 다음과 같다.

```text
BuyStockService
    ↓
StockBrokerPort
    ↓
TossStockBrokerAdapter
    ↓
TossClient
    ↓
Toss API
```

---

## 9. 증권사 API 연동 구조

```text
trading
├── application
│   └── port
│       └── out
│           └── StockBrokerPort
│
└── adapter
    └── out
        └── broker
            └── toss
                ├── TossStockBrokerAdapter
                ├── TossClient
                ├── TossOrderRequest
                ├── TossOrderResponse
                └── TossApiProperties
```

Port 예시:

```java
public interface StockBrokerPort {

	OrderResult buy(BuyOrderCommand command);

	OrderResult sell(SellOrderCommand command);
}
```

Adapter 예시:

```java

@Component
class TossStockBrokerAdapter implements StockBrokerPort {

	private final TossClient tossClient;

	TossStockBrokerAdapter(final TossClient tossClient) {
		this.tossClient = tossClient;
	}

	@Override
	public OrderResult buy(final BuyOrderCommand command) {
		TossOrderRequest request = TossOrderRequest.from(command);
		TossOrderResponse response = tossClient.buy(request);

		return response.toResult();
	}

	@Override
	public OrderResult sell(final SellOrderCommand command) {
		TossOrderRequest request = TossOrderRequest.from(command);
		TossOrderResponse response = tossClient.sell(request);

		return response.toResult();
	}
}
```

---

## 10. AI API 연동 구조

AI API도 외부 시스템이다.

따라서 Analysis 모듈의 Adapter Out에서 처리한다.

```text
analysis
├── application
│   └── port
│       └── out
│           └── AiClientPort
│
└── adapter
    └── out
        └── ai
            └── openai
                ├── OpenAiAdapter
                ├── OpenAiClient
                ├── OpenAiRequest
                ├── OpenAiResponse
                └── OpenAiProperties
```

---

## 11. DB 접근 방식

DB도 외부 시스템으로 본다.

따라서 Application Service가 Repository, Mapper, Entity를 직접 사용하지 않는다.

잘못된 예시는 다음과 같다.

```java

@UseCase
public class BuyStockService {

	private final StockOrderJpaRepository stockOrderJpaRepository;
}
```

올바른 흐름은 다음과 같다.

```text
BuyStockService
    ↓
StockOrderPersistencePort
    ↓
StockOrderPersistenceAdapter
    ↓
JpaRepository 또는 MyBatis Mapper
    ↓
DB
```

---

## 12. Persistence 구조

```text
trading
├── application
│   └── port
│       └── out
│           └── StockOrderPersistencePort
│
└── adapter
    └── out
        └── persistence
            ├── StockOrderPersistenceAdapter
            ├── StockOrderJpaRepository
            ├── StockOrderEntity
            └── StockOrderMapper
```

Port 예시:

```java
public interface StockOrderPersistencePort {

	StockOrder save(StockOrder stockOrder);

	Optional<StockOrder> findByOrderId(String orderId);
}
```

Adapter 예시:

```java

@Component
class StockOrderPersistenceAdapter implements StockOrderPersistencePort {

	private final StockOrderJpaRepository stockOrderJpaRepository;

	StockOrderPersistenceAdapter(
		final StockOrderJpaRepository stockOrderJpaRepository
	) {
		this.stockOrderJpaRepository = stockOrderJpaRepository;
	}

	@Override
	public StockOrder save(final StockOrder stockOrder) {
		StockOrderEntity entity = StockOrderEntity.from(stockOrder);
		StockOrderEntity savedEntity = stockOrderJpaRepository.save(entity);

		return savedEntity.toDomain();
	}

	@Override
	public Optional<StockOrder> findByOrderId(final String orderId) {
		return stockOrderJpaRepository.findByOrderId(orderId)
			.map(StockOrderEntity::toDomain);
	}
}
```

---

## 13. 문서 생성 및 저장 방식

문서 생성, PDF 변환, 이미지 변환, 파일 저장, 알림 전송도 외부 기술 의존성이 강하다.

따라서 Reporting 모듈에서 Port로 추상화한다.

```text
reporting
├── application
│   └── port
│       └── out
│           ├── PdfConvertPort
│           ├── ImageConvertPort
│           ├── FileStoragePort
│           └── NotificationPort
│
└── adapter
    └── out
        ├── pdf
        ├── image
        ├── storage
        └── notification
```

---

## 14. 모듈 경계 검증

모듈 간 규칙은 테스트로 검증한다.

```java
import org.junit.jupiter.api.Test;
import org.springframework.modulith.core.ApplicationModules;

class TomasModulithTests {

	@Test
	void verifyModularity() {
		ApplicationModules modules = ApplicationModules.of(TomasApplication.class);
		modules.verify();
	}
}
```

이 테스트는 Pull Request 단계에서 반드시 실행한다.

---

## 15. 현재 구조에서 수정 권장 사항

현재 구조에 있는 다음 패키지는 이동을 권장한다.

```text
trading.client.TossClient
```

권장 위치는 다음과 같다.

```text
trading.adapter.out.broker.toss.TossClient
```

이유는 다음과 같다.

```text
1. TossClient는 외부 API 호출 구현체다.
2. 외부 API 호출은 Adapter Out의 책임이다.
3. Application Service가 Client를 직접 참조하지 않도록 강제할 수 있다.
4. 향후 KIS, Kiwoom 등 다른 증권사 API 추가가 쉬워진다.
```

---

## 16. 최종 규칙

TOMAS의 모듈 통신 및 외부 시스템 연동 규칙은 다음과 같다.

```text
1. 다른 모듈과 동기 통신할 때는 Public UseCase를 사용한다.
2. 후속 처리는 Event를 사용한다.
3. 다른 모듈의 내부 Service를 직접 참조하지 않는다.
4. 다른 모듈의 Entity를 직접 참조하지 않는다.
5. 외부 API 호출은 Adapter Out에서 처리한다.
6. DB 접근은 Persistence Adapter에서 처리한다.
7. Application Service는 Port 인터페이스에만 의존한다.
8. Client, Repository, Mapper는 Application Service에서 직접 사용하지 않는다.
9. Common에는 비즈니스 로직을 넣지 않는다.
10. 모듈 경계는 Spring Modulith 테스트로 검증한다.
```

---

## 17. 결론

TOMAS는 하나의 애플리케이션으로 빠르게 개발하되, 내부 구조는 독립적인 모듈처럼 관리한다.

이를 통해 다음 효과를 얻는다.

```text
1. 초기 개발 속도를 유지할 수 있다.
2. 운영 복잡도를 낮출 수 있다.
3. 모듈 간 결합을 줄일 수 있다.
4. 증권사 API, AI API, 문서 생성 기술 변경에 유연하게 대응할 수 있다.
5. 향후 물리적 멀티모듈 또는 MSA 전환이 쉬워진다.
```