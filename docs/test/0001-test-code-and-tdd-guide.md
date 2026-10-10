# TST-0001 테스트 코드 및 TDD 개발 가이드

- 상태: Accepted
- 날짜: 2026-06-27
- 결정자: Sei Kim
- 버전: v1

---

## 1. 목적

본 문서는 TOMAS 프로젝트에서 일관된 테스트 코드와 테스트 케이스를 작성하기 위한 기준을 정의한다.

테스트는 단순히 코드 커버리지를 올리기 위한 수단이 아니다. 다음을 보장하기 위한 **실행 가능한 명세서**로 취급한다.

- 비즈니스 요구사항이 코드에 정확히 반영되었는지 검증한다.
- 변경이나 리팩터링 이후에도 기존 기능이 유지되는지 보장한다.
- 버그가 재발하지 않도록 회귀 테스트를 제공한다.
- 모듈 간 의존성과 외부 시스템 연동이 설계 규칙을 지키는지 검증한다.
- 신규 개발자가 테스트를 통해 기능의 의도와 정책을 빠르게 파악할 수 있게 한다.

---

## 2. 핵심 원칙

### 2.1 테스트 없는 기능 구현은 완료가 아니다

기능 구현은 아래 조건을 모두 만족해야 완료된 것으로 판단한다.

- 요구사항을 검증하는 자동화 테스트가 존재한다.
- 테스트가 로컬과 CI 환경에서 반복 가능하게 성공한다.
- 실패 시 원인을 이해할 수 있는 테스트 이름과 검증 메시지를 제공한다.
- 핵심 비즈니스 규칙의 정상, 경계, 예외 흐름을 검증한다.

---

### 2.2 TDD를 기본 개발 방식으로 사용한다

모든 로직을 기계적으로 TDD로 개발해야 한다는 뜻은 아니다.

다만 다음 영역은 반드시 TDD 방식으로 개발한다.

- 도메인 규칙
- 주문 가능 여부 판단
- 매수 및 매도 정책
- 금액, 수량, 잔고 계산
- 수수료 및 세금 계산
- AI 의견에 따른 의사결정 규칙
- 리포트 생성 조건
- 상태 전이
- 예외 처리 정책
- 외부 API 응답 변환 규칙

TDD는 아래 순서를 반복한다.

```text
Red → Green → Refactor
```

| 단계       | 목적                | 수행 내용                            |
|----------|-------------------|----------------------------------|
| Red      | 실패하는 요구사항을 명확히 한다 | 가장 작은 단위의 실패 테스트를 작성한다           |
| Green    | 테스트를 통과시킨다        | 최소한의 구현으로 테스트를 통과시킨다             |
| Refactor | 구조를 개선한다          | 중복 제거, 이름 개선, 책임 분리, 설계 개선을 수행한다 |

---

### 2.3 한 번에 하나의 행동만 검증한다

하나의 테스트는 가능한 한 하나의 비즈니스 행동 또는 규칙만 검증한다.

좋은 예시는 다음과 같다.

```java

@Test
void 주문_가능_잔고보다_큰_매수_금액이면_예외가_발생한다() {
	/* given */
	Account account = Account.of(Money.won(10_000));

	/* when & then */
	assertThatThrownBy(() -> account.withdraw(Money.won(10_001)))
		.isInstanceOf(InsufficientBalanceException.class);
}
```

좋지 않은 예시는 다음과 같다.

```java

@Test
void 계좌_테스트() {
	// 잔고 조회, 입금, 출금, 예외, 거래 이력 저장까지 모두 검증
}
```

테스트가 실패했을 때 원인을 바로 알 수 없다면, 하나의 테스트에 너무 많은 책임이 섞였을 가능성이 높다.

---

### 2.4 구현이 아니라 행동을 검증한다

테스트는 내부 구현 순서보다 외부에서 관찰 가능한 결과와 비즈니스 규칙을 검증한다.

다음은 피해야 한다.

- private 메서드를 직접 테스트하려는 구조
- 모든 내부 메서드 호출 순서를 과도하게 검증하는 테스트
- 리팩터링만 했는데 테스트가 대량으로 깨지는 구조
- getter, setter, 생성자만 검증하는 의미 없는 테스트

다음은 권장한다.

- 입력에 따른 반환값 검증
- 상태 변경 검증
- 예외 타입 및 예외 메시지 검증
- 외부 협력자 호출 여부 검증
- 이벤트 발행 여부 검증
- 저장된 데이터 또는 API 응답 검증

---

## 3. 테스트 코드 기본 구조

### 3.1 Given - When - Then 구조를 사용한다

모든 테스트는 기본적으로 Given - When - Then 구조를 따른다.

```java

@Test
void 보유_현금보다_큰_금액으로_매수를_요청하면_예외가_발생한다() {
	/* given */
	BuyStockService buyStockService = new BuyStockService(
		accountPort,
		stockOrderPort,
		eventPublisherPort
	);

	BuyStockCommand command = new BuyStockCommand(
		"AAPL",
		10,
		Money.won(200_000)
	);

	given(accountPort.getAccount())
		.willReturn(Account.of(Money.won(100_000)));

	/* when & then */
	assertThatThrownBy(() -> buyStockService.buy(command))
		.isInstanceOf(InsufficientBalanceException.class)
		.hasMessage("주문 가능 금액이 부족합니다.");
}
```

| 구분    | 역할                                   |
|-------|--------------------------------------|
| Given | 테스트에 필요한 상태, 객체, 입력값, Mock 동작을 준비한다  |
| When  | 검증하려는 단일 행동을 수행한다                    |
| Then  | 반환값, 상태 변화, 예외, 협력자 호출, 이벤트 발행을 검증한다 |

---

### 3.2 Arrange - Act - Assert는 Given - When - Then과 같은 의미로 사용한다

프로젝트에서는 가독성을 위해 주석을 다음 형식으로 통일한다.

```java
/* given */

/* when */

/* then */
```

`Arrange - Act - Assert`, `Given - When - Then`을 혼용하지 않는다.

---

### 3.3 테스트 메서드 이름은 한글 문장 형태를 사용한다

테스트 이름은 기능의 조건과 기대 결과를 읽을 수 있어야 한다.

권장 형식은 다음과 같다.

```text
행동_조건이면_기대결과한다
```

예시:

```java
void 주문_가능_잔고가_충분하면_매수_주문을_생성한다()

void 주문_가능_잔고가_부족하면_InsufficientBalanceException이_발생한다()

void 만료된_접근_토큰이면_새로운_토큰을_발급받는다()

void 외부_증권사_API_응답이_실패하면_ExternalApiException이_발생한다()

void 매수_주문이_완료되면_주문_완료_이벤트를_발행한다()
```

다음과 같은 이름은 사용하지 않는다.

```java
void test1()

void buyTest()

void success()

void 실패()
```

---

### 3.4 `@DisplayName`은 보조 수단으로만 사용한다

테스트 메서드 이름 자체가 충분히 읽히면 `@DisplayName`은 생략한다.

```java

@Test
void 주문_가능_잔고가_부족하면_예외가_발생한다() {
}
```

테스트 이름만으로 맥락을 표현하기 어렵거나, 비즈니스 용어를 더 자연스럽게 보여야 할 때만 사용한다.

```java

@Test
@DisplayName("미국 장 마감 후에는 일반 주문을 요청할 수 없다")
void 미국_장_마감_후_일반_주문을_요청하면_예외가_발생한다() {
}
```

---

### 3.5 테스트 데이터와 결과를 로그로 확인한다

테스트는 주요 입력, 기대값, 실제 결과와 상태 변화를 `DEBUG` 또는 `INFO` 로그로 적극적으로 기록한다. 로그는 실패 원인을 추적하는 보조 수단이며 Assertion을 대체하지 않는다.

```java
@Slf4j
class BuyStockServiceTest {

	@Test
	void 주문_가능_잔고가_충분하면_매수_주문을_생성한다() {
		/* given */
		BuyStockCommand command = createCommand();
		log.info("Testing buy order. stockCode={}, quantity={}", command.stockCode(), command.quantity());

		/* when */
		BuyStockResult result = buyStockService.buy(command);
		log.info("Buy order result. orderId={}, status={}", result.orderId(), result.status());

		/* then */
		assertThat(result.status()).isEqualTo(OrderStatus.COMPLETED);
	}
}
```

다음 정보는 테스트 로그에도 기록하지 않는다.

- Access Token과 API Secret
- 전체 계좌번호
- 비밀번호와 인증 정보
- 개인 식별 정보
- 외부 전송이 제한된 금융 정보

---

## 4. TDD 개발 절차

### 4.1 기능 개발 전 테스트 케이스를 먼저 도출한다

기능 구현 전 아래 질문에 답한다.

1. 이 기능의 정상 흐름은 무엇인가?
2. 어떤 입력값이 허용되는가?
3. 어떤 입력값이 거부되어야 하는가?
4. 경계값은 무엇인가?
5. 외부 시스템 실패 시 어떻게 동작해야 하는가?
6. 상태가 변경되는가?
7. 이벤트가 발행되는가?
8. 재시도 또는 중복 요청이 발생하면 어떻게 처리되는가?
9. 트랜잭션 실패 시 데이터가 일관되게 유지되는가?

---

### 4.2 테스트 케이스 작성 순서

기능 하나를 개발할 때 아래 순서를 권장한다.

```text
1. 가장 단순한 정상 케이스 작성
2. 경계값 케이스 작성
3. 예외 케이스 작성
4. 상태 변경 케이스 작성
5. 외부 협력자 실패 케이스 작성
6. 이벤트 발행 또는 후속 처리 케이스 작성
7. 중복 요청 및 멱등성 케이스 작성
8. 리팩터링 후 전체 테스트 실행
```

---

### 4.3 예시: 매수 주문 기능의 TDD 흐름

#### Red: 실패하는 테스트 작성

```java

@Test
void 주문_가능_잔고가_충분하면_매수_주문을_생성한다() {
	/* given */
	BuyStockCommand command = new BuyStockCommand(
		"AAPL",
		10,
		Money.won(100_000)
	);

	given(accountPort.getAccount())
		.willReturn(Account.of(Money.won(200_000)));

	given(stockOrderPort.order(any()))
		.willReturn(new StockOrderResult("ORDER-001", OrderStatus.COMPLETED));

	/* when */
	BuyStockResult result = buyStockService.buy(command);

	/* then */
	assertThat(result.orderId()).isEqualTo("ORDER-001");
	assertThat(result.status()).isEqualTo(OrderStatus.COMPLETED);
}
```

#### Green: 최소 구현

```java
public BuyStockResult buy(final BuyStockCommand command) {
	Account account = accountPort.getAccount();

	if (!account.canWithdraw(command.amount())) {
		throw new InsufficientBalanceException();
	}

	StockOrderResult orderResult = stockOrderPort.order(
		StockOrderRequest.buy(command.stockCode(), command.quantity(), command.amount())
	);

	return new BuyStockResult(orderResult.orderId(), orderResult.status());
}
```

#### Refactor: 책임과 의도를 개선

```java
public BuyStockResult buy(final BuyStockCommand command) {
	Account account = accountPort.getAccount();
	account.validateWithdrawable(command.amount());

	StockOrderResult orderResult = stockOrderPort.order(
		StockOrderRequest.buy(command.stockCode(), command.quantity(), command.amount())
	);

	eventPublisherPort.publish(
		new StockOrderCompletedEvent(
			orderResult.orderId(),
			command.stockCode(),
			OrderType.BUY
		)
	);

	return BuyStockResult.from(orderResult);
}
```

---

## 5. 테스트 분류 및 적용 기준

프로젝트는 테스트 피라미드 관점을 사용한다.

단, 테스트 개수의 비율을 기계적으로 강제하지 않는다. 빠르고 작은 단위의 테스트를 충분히 확보하면서, 실제 연동 위험이 큰 영역에는 통합 테스트를 추가한다.

```text
             E2E / 운영 시나리오 테스트
          모듈 통합 / API 통합 테스트
       Repository / Client / Adapter 통합 테스트
    Domain / Application Service 단위 테스트
```

| 테스트 유형   | 목적                 | 실행 속도 | 외부 의존성            | 주요 대상                            |
|----------|--------------------|------:|-------------------|----------------------------------|
| 단위 테스트   | 도메인 규칙과 서비스 로직 검증  | 매우 빠름 | Mock 또는 없음        | Domain, Application Service      |
| 슬라이스 테스트 | 특정 Spring 계층 검증    |    빠름 | 일부 Spring Context | Controller, Repository           |
| 통합 테스트   | 실제 기술 연동 검증        |    보통 | Testcontainers 등  | DB, Redis, Kafka, 외부 API Adapter |
| 모듈 테스트   | 모듈 경계와 모듈 단위 흐름 검증 |    보통 | 제한된 Context       | Spring Modulith Module           |
| E2E 테스트  | 사용자 시나리오와 전체 흐름 검증 |    느림 | 실제와 유사한 환경        | 핵심 주문, 리포트, 배치                   |

---

## 6. 계층별 테스트 작성 기준

## 6.1 Domain 테스트

도메인 객체는 Spring Context 없이 순수 Java 단위 테스트로 검증한다.

대상 예시:

- Money
- StockQuantity
- StockOrder
- Account
- Portfolio
- TradingDecision
- OrderStatus
- FeePolicy
- MarketSession

도메인 테스트에서는 Mock 사용을 최소화한다.

```java
class MoneyTest {

	@Test
	void 같은_통화의_금액은_더할_수_있다() {
		/* given */
		Money first = Money.won(10_000);
		Money second = Money.won(20_000);

		/* when */
		Money result = first.plus(second);

		/* then */
		assertThat(result).isEqualTo(Money.won(30_000));
	}

	@Test
	void 금액이_음수이면_예외가_발생한다() {
		/* when & then */
		assertThatThrownBy(() -> Money.won(-1))
			.isInstanceOf(IllegalArgumentException.class)
			.hasMessage("금액은 0 이상이어야 합니다.");
	}
}
```

도메인 테스트에서 반드시 검토할 항목:

- 정상값
- 최소값
- 최대값
- 0
- 음수
- null
- 빈 문자열
- 중복 상태 전이
- 허용되지 않은 상태 전이
- 동등성
- 불변성

---

## 6.2 Application Service 테스트

Application Service는 유스케이스 흐름을 검증한다.

외부 시스템은 Port 인터페이스로 Mock 처리한다.

대상 예시:

- BuyStockService
- SellStockService
- GetAccountService
- GenerateTradingReportService
- IssueAuthTokenService
- SendMarketReportService

```java

@ExtendWith(MockitoExtension.class)
class BuyStockServiceTest {

	@Mock
	private AccountPort accountPort;

	@Mock
	private StockOrderPort stockOrderPort;

	@Mock
	private EventPublisherPort eventPublisherPort;

	@InjectMocks
	private BuyStockService buyStockService;

	@Test
	void 주문_가능_잔고가_충분하면_매수_주문을_생성하고_완료_이벤트를_발행한다() {
		/* given */
		BuyStockCommand command = new BuyStockCommand(
			"AAPL",
			10,
			Money.won(100_000)
		);

		given(accountPort.getAccount())
			.willReturn(Account.of(Money.won(200_000)));

		given(stockOrderPort.order(any()))
			.willReturn(new StockOrderResult("ORDER-001", OrderStatus.COMPLETED));

		/* when */
		BuyStockResult result = buyStockService.buy(command);

		/* then */
		assertThat(result.orderId()).isEqualTo("ORDER-001");
		assertThat(result.status()).isEqualTo(OrderStatus.COMPLETED);

		then(stockOrderPort).should()
			.order(argThat(request ->
				request.stockCode().equals("AAPL")
					&& request.quantity() == 10
					&& request.orderType() == OrderType.BUY
			));

		then(eventPublisherPort).should()
			.publish(argThat(event ->
				event instanceof StockOrderCompletedEvent completedEvent
					&& completedEvent.orderId().equals("ORDER-001")
			));
	}
}
```

Application Service 테스트 기준:

- 유스케이스의 결과를 우선 검증한다.
- 외부 Port 호출은 필요한 경우에만 검증한다.
- Mock 호출 순서는 비즈니스상 순서가 중요한 경우에만 검증한다.
- Repository, Client, Publisher 구현체를 직접 Mock하지 않고 Port를 Mock한다.
- 성공, 실패, 경계값, 외부 연동 실패, 이벤트 발행을 검증한다.

---

## 6.3 Controller 테스트

Controller는 HTTP 요청 및 응답 계약을 검증한다.

`@WebMvcTest`와 `MockMvc`를 기본으로 사용한다.

검증 대상:

- URL
- HTTP Method
- Request Body
- Query Parameter
- Validation
- HTTP Status
- Response Body
- 예외 응답 형식
- 인증 및 인가

```java

@WebMvcTest(StockOrderController.class)
class StockOrderControllerTest {

	@Autowired
	private MockMvc mockMvc;

	@MockBean
	private BuyStockUseCase buyStockUseCase;

	@Test
	void 매수_주문을_요청하면_201_Created를_반환한다() throws Exception {
		/* given */
		given(buyStockUseCase.buy(any()))
			.willReturn(new BuyStockResponse("ORDER-001", "COMPLETED"));

		String request = """
			{
			  "stockCode": "AAPL",
			  "quantity": 10,
			  "price": 100000
			}
			""";

		/* when & then */
		mockMvc.perform(post("/api/v1/orders/buy")
				.contentType(MediaType.APPLICATION_JSON)
				.content(request))
			.andExpect(status().isCreated())
			.andExpect(jsonPath("$.orderId").value("ORDER-001"))
			.andExpect(jsonPath("$.status").value("COMPLETED"));
	}

	@Test
	void 수량이_0이면_400_Bad_Request를_반환한다() throws Exception {
		/* given */
		String request = """
			{
			  "stockCode": "AAPL",
			  "quantity": 0,
			  "price": 100000
			}
			""";

		/* when & then */
		mockMvc.perform(post("/api/v1/orders/buy")
				.contentType(MediaType.APPLICATION_JSON)
				.content(request))
			.andExpect(status().isBadRequest())
			.andExpect(jsonPath("$.code").value("INVALID_INPUT"));
	}
}
```

Controller 테스트에서 검증하지 않는 항목:

- 복잡한 비즈니스 계산
- 도메인 정책의 세부 구현
- Repository 저장 결과
- 외부 증권사 API 호출 구현

해당 항목은 Service, Domain, Adapter 테스트에서 검증한다.

---

## 6.4 Repository 테스트

Repository는 실제 데이터베이스 동작을 검증한다.

`@DataJpaTest` 또는 Testcontainers 기반 통합 테스트를 사용한다.

H2와 운영 DB의 문법, 인덱스, 락, JSON 타입, 날짜 함수, SQL 동작이 달라질 수 있으므로, 운영 DB와 차이가 큰 쿼리는 Testcontainers 기반으로 검증한다.

검증 대상:

- 저장
- 조회
- 수정
- 삭제
- 페이징
- 정렬
- 유니크 제약 조건
- 인덱스가 필요한 조회 패턴
- Native Query
- Lock
- 날짜 및 시간 조건
- 트랜잭션 동작

```java

@DataJpaTest
class StockOrderJpaRepositoryTest {

	@Autowired
	private StockOrderJpaRepository stockOrderJpaRepository;

	@Test
	void 종목코드와_주문상태로_주문을_조회한다() {
		/* given */
		StockOrderEntity order = StockOrderEntity.builder()
			.orderId("ORDER-001")
			.stockCode("AAPL")
			.status(OrderStatus.COMPLETED)
			.build();

		stockOrderJpaRepository.save(order);

		/* when */
		List<StockOrderEntity> orders =
			stockOrderJpaRepository.findByStockCodeAndStatus(
				"AAPL",
				OrderStatus.COMPLETED
			);

		/* then */
		assertThat(orders)
			.extracting(StockOrderEntity::getOrderId)
			.containsExactly("ORDER-001");
	}
}
```

---

## 6.5 외부 API Client 테스트

외부 API Adapter는 다음 두 종류의 테스트를 작성한다.

| 구분           | 목적                             | 도구 예시                       |
|--------------|--------------------------------|-----------------------------|
| 계약 및 요청 테스트  | 요청 URL, Header, Body, 응답 매핑 검증 | MockWebServer, WireMock     |
| 실제 연동 통합 테스트 | 실제와 유사한 인프라 연동 검증              | Testcontainers, Sandbox API |

외부 증권사 API, AI API, Discord, Telegram, Email, S3 등은 실패 가능성을 반드시 고려한다.

필수 테스트 케이스:

- 정상 응답
- 인증 실패
- 권한 없음
- 타임아웃
- 4xx 응답
- 5xx 응답
- 응답 Body 누락
- 예상하지 못한 응답 형식
- 재시도 가능 여부
- 중복 요청
- Rate Limit
- Circuit Breaker 또는 Fallback 정책

```java
class TossAccountAdapterTest {

	private MockWebServer mockWebServer;
	private TossAccountAdapter tossAccountAdapter;

	@BeforeEach
	void setUp() throws IOException {
		mockWebServer = new MockWebServer();
		mockWebServer.start();

		tossAccountAdapter = new TossAccountAdapter(
			WebClient.builder()
				.baseUrl(mockWebServer.url("/").toString())
				.build()
		);
	}

	@AfterEach
	void tearDown() throws IOException {
		mockWebServer.shutdown();
	}

	@Test
	void 계좌_조회_API가_성공하면_도메인_계좌_객체로_변환한다() {
		/* given */
		mockWebServer.enqueue(
			new MockResponse()
				.setResponseCode(200)
				.setBody("""
					{
					  "balance": 100000,
					  "currency": "KRW"
					}
					""")
				.addHeader("Content-Type", "application/json")
		);

		/* when */
		Account account = tossAccountAdapter.getAccount();

		/* then */
		assertThat(account.balance()).isEqualTo(Money.won(100_000));
	}
}
```

---

## 6.6 Event 테스트

이벤트는 발행 사실과 소비 결과를 분리해서 검증한다.

### 이벤트 발행 테스트

```java

@Test
void 매수_주문이_완료되면_주문_완료_이벤트를_발행한다() {
	/* given */
	given(accountPort.getAccount())
		.willReturn(Account.of(Money.won(200_000)));

	given(stockOrderPort.order(any()))
		.willReturn(new StockOrderResult("ORDER-001", OrderStatus.COMPLETED));

	/* when */
	buyStockService.buy(
		new BuyStockCommand("AAPL", 10, Money.won(100_000))
	);

	/* then */
	then(eventPublisherPort).should()
		.publish(argThat(event ->
			event instanceof StockOrderCompletedEvent completedEvent
				&& completedEvent.orderId().equals("ORDER-001")
		));
}
```

### 이벤트 소비 테스트

```java

@Test
void 주문_완료_이벤트를_수신하면_거래_리포트를_생성한다() {
	/* given */
	StockOrderCompletedEvent event =
		new StockOrderCompletedEvent("ORDER-001", "AAPL", OrderType.BUY);

	/* when */
	tradeReportEventListener.handle(event);

	/* then */
	then(tradeReportUseCase).should()
		.generate("ORDER-001");
}
```

이벤트 테스트 기준:

- 이벤트 이름은 과거형 사실을 표현한다.
- 이벤트 Payload에는 필요한 식별자와 최소한의 사실만 포함한다.
- 이벤트 발행 실패 또는 소비 실패 시 정책을 명확히 테스트한다.
- 비동기 소비자는 중복 수신에 안전하도록 멱등성을 검증한다.
- 이벤트 처리 실패에 대한 재시도 및 Dead Letter Queue 정책이 있다면 함께 검증한다.

---

## 6.7 Spring Modulith 모듈 테스트

TOMAS는 모듈형 구조를 사용하므로, 모듈 내부 기능뿐 아니라 모듈 경계도 검증한다.

### 구조 검증 테스트

```java
class TomasModularityTest {

	@Test
	void 모듈_의존성_규칙을_검증한다() {
		ApplicationModules.of(TomasApplication.class)
			.verify();
	}
}
```

### 모듈 단위 통합 테스트

```java

@ApplicationModuleTest
class TradingModuleIntegrationTest {

	@Autowired
	private BuyStockUseCase buyStockUseCase;

	@Test
	void Trading_모듈은_매수_유스케이스를_제공한다() {
		/* given */
		BuyStockCommand command = new BuyStockCommand(
			"AAPL",
			10,
			Money.won(100_000)
		);

		/* when */
		BuyStockResult result = buyStockUseCase.buy(command);

		/* then */
		assertThat(result).isNotNull();
	}
}
```

모듈 테스트 기준:

- 다른 모듈의 내부 구현에 직접 의존하지 않는다.
- 다른 모듈과의 통신은 공개 API, Port, Event만 사용한다.
- 모듈 경계 위반은 구조 검증 테스트에서 즉시 실패해야 한다.
- 공통 모듈은 최소한의 범용 기능만 제공한다.
- 특정 도메인의 정책이 `common`으로 이동하지 않도록 검증한다.

---

## 7. Mockito 사용 규칙

### 7.1 Mock은 외부 협력자에만 사용한다

Mock 사용 대상:

- 외부 API Port
- Repository Port
- Event Publisher Port
- Clock
- UUID Generator
- File Storage Port
- Email Sender Port
- Message Broker Port

Mock 사용을 지양하는 대상:

- Value Object
- Domain Entity
- Command
- Response DTO
- 단순 Mapper
- Collection
- Money, Quantity, Price와 같은 도메인 값 객체

---

### 7.2 불필요한 Stubbing을 작성하지 않는다

테스트에서 실제로 호출되지 않는 Stubbing은 제거한다.

좋지 않은 예시:

```java

@BeforeEach
void setUp() {
	given(accountPort.getAccount())
		.willReturn(Account.of(Money.won(100_000)));

	given(stockOrderPort.order(any()))
		.willReturn(new StockOrderResult("ORDER-001", OrderStatus.COMPLETED));

	given(eventPublisherPort.publish(any()))
		.willReturn(null);
}
```

모든 테스트가 위 Stubbing을 필요로 하지 않는다면 테스트의 의도가 흐려진다.

권장 예시:

```java

@Test
void 매수_주문이_성공하면_주문_완료_이벤트를_발행한다() {
	/* given */
	given(accountPort.getAccount())
		.willReturn(Account.of(Money.won(200_000)));

	given(stockOrderPort.order(any()))
		.willReturn(new StockOrderResult("ORDER-001", OrderStatus.COMPLETED));

	/* when */
	buyStockService.buy(
		new BuyStockCommand("AAPL", 10, Money.won(100_000))
	);

	/* then */
	then(eventPublisherPort).should()
		.publish(any(StockOrderCompletedEvent.class));
}
```

---

### 7.3 `lenient()` 사용은 예외적으로만 허용한다

`lenient()`는 불필요한 Stubbing 오류를 숨길 수 있으므로 기본적으로 사용하지 않는다.

허용되는 경우:

- 공통 Fixture가 불가피하게 여러 테스트에서 재사용되는 경우
- 특정 Parameterized Test에서 일부 인자만 Stubbing을 사용하는 경우
- 외부 라이브러리 또는 프레임워크 제약으로 Strict Stubbing 적용이 어려운 경우

사용 시 사유를 주석으로 남긴다.

```java
lenient().

when(clock.instant())
	.

thenReturn(Instant.parse("2026-06-27T00:00:00Z"));
```

---

### 7.4 `verify()`는 필요한 상호작용만 검증한다

다음과 같은 과도한 검증은 피한다.

```java
then(accountPort).

should().

getAccount();

then(stockOrderPort).

should().

order(any());

then(eventPublisherPort).

should().

publish(any());

then(accountPort).

shouldHaveNoMoreInteractions();

then(stockOrderPort).

shouldHaveNoMoreInteractions();

then(eventPublisherPort).

shouldHaveNoMoreInteractions();
```

아래처럼 비즈니스적으로 중요한 호출만 검증한다.

```java
then(stockOrderPort).

should()
    .

order(argThat(request ->
	request.

orderType() ==OrderType.BUY
            &&request.

stockCode().

equals("AAPL")
    ));
```

---

## 8. Assertion 작성 규칙

### 8.1 AssertJ를 기본 Assertion 도구로 사용한다

```java
assertThat(result.orderId()).

isEqualTo("ORDER-001");

assertThat(result.status()).

isEqualTo(OrderStatus.COMPLETED);

assertThat(orders).

hasSize(1);

assertThatThrownBy(() ->account.

withdraw(Money.won(200_000)))
	.

isInstanceOf(InsufficientBalanceException .class)
    .

hasMessage("주문 가능 금액이 부족합니다.");
```

---

### 8.2 한 테스트에서는 관련 있는 Assertion만 묶는다

```java
assertThat(result)
    .

extracting(
	BuyStockResult::orderId,
	BuyStockResult::status
)
    .

containsExactly(
        "ORDER-001",
	OrderStatus.COMPLETED
	);
```

---

### 8.3 예외 테스트는 예외 타입과 의미를 함께 검증한다

```java
assertThatThrownBy(() ->buyStockService.

buy(command))
	.

isInstanceOf(InsufficientBalanceException .class)
    .

hasMessage("주문 가능 금액이 부족합니다.");
```

예외 메시지가 API 응답 또는 사용자 메시지로 노출되지 않는다면, 메시지 전체 일치 대신 핵심 문구 검증을 고려한다.

```java
assertThatThrownBy(() ->buyStockService.

buy(command))
	.

isInstanceOf(InsufficientBalanceException .class)
    .

hasMessageContaining("잔고");
```

---

## 9. Parameterized Test 사용 기준

같은 규칙을 여러 입력값으로 검증해야 한다면 Parameterized Test를 사용한다.

적합한 대상:

- 유효성 검증
- 경계값
- 상태 전이
- 금액 계산
- 수수료 계산
- 문자열 포맷 검증
- 거래 가능 시간 검증

```java

@ParameterizedTest
@CsvSource({
	"0, false",
	"1, true",
	"10, true",
	"-1, false"
})
void 주문_수량은_1_이상이어야_한다(
	final int quantity,
	final boolean expected
) {
	/* when */
	boolean result = StockQuantity.isValid(quantity);

	/* then */
	assertThat(result).isEqualTo(expected);
}
```

복잡한 객체가 필요한 경우 `@MethodSource`를 사용한다.

```java

@ParameterizedTest
@MethodSource("invalidCommands")
void 유효하지_않은_매수_명령이면_예외가_발생한다(
	final BuyStockCommand command
) {
	/* when & then */
	assertThatThrownBy(() -> buyStockService.buy(command))
		.isInstanceOf(InvalidStockOrderException.class);
}

private static Stream<BuyStockCommand> invalidCommands() {
	return Stream.of(
		new BuyStockCommand("", 10, Money.won(100_000)),
		new BuyStockCommand("AAPL", 0, Money.won(100_000)),
		new BuyStockCommand("AAPL", 10, Money.won(-1))
	);
}
```

---

## 10. Fixture 및 테스트 데이터 관리

### 10.1 테스트 데이터는 테스트 내부에 가깝게 둔다

테스트에서만 사용하는 데이터는 가능한 한 테스트 메서드 내부에서 생성한다.

```java

@Test
void 매수_주문을_생성한다() {
	/* given */
	BuyStockCommand command = new BuyStockCommand(
		"AAPL",
		10,
		Money.won(100_000)
	);

	// ...
}
```

---

### 10.2 반복되는 Fixture만 Fixture Factory로 추출한다

테스트 데이터가 반복되거나 의미가 복잡할 때만 Factory를 만든다.

```java
public final class StockOrderFixture {

	private StockOrderFixture() {
	}

	public static StockOrder completedBuyOrder() {
		return StockOrder.builder()
			.orderId("ORDER-001")
			.stockCode("AAPL")
			.orderType(OrderType.BUY)
			.status(OrderStatus.COMPLETED)
			.quantity(10)
			.price(Money.won(100_000))
			.build();
	}

	public static StockOrder pendingSellOrder() {
		return StockOrder.builder()
			.orderId("ORDER-002")
			.stockCode("TSLA")
			.orderType(OrderType.SELL)
			.status(OrderStatus.PENDING)
			.quantity(5)
			.price(Money.won(200_000))
			.build();
	}
}
```

Fixture가 너무 범용적이거나 옵션이 많아지면 테스트의 의도가 숨겨질 수 있으므로 주의한다.

---

### 10.3 랜덤 데이터는 기본적으로 사용하지 않는다

테스트 데이터는 재현 가능해야 한다.

다음은 피한다.

```java
String orderId = UUID.randomUUID().toString();
LocalDateTime now = LocalDateTime.now();
```

권장 예시:

```java
Clock fixedClock = Clock.fixed(
	Instant.parse("2026-06-27T00:00:00Z"),
	ZoneOffset.UTC
);

UUID fixedOrderId = UUID.fromString(
	"00000000-0000-0000-0000-000000000001"
);
```

랜덤값을 사용해야 한다면 실패 시 해당 값을 확인할 수 있도록 로그 또는 테스트 출력에 남긴다.

---

## 11. 시간, 날짜, 비동기 처리 테스트

### 11.1 현재 시간은 직접 호출하지 않는다

비즈니스 로직에서 `LocalDateTime.now()` 또는 `Instant.now()`를 직접 호출하지 않는다.

`Clock`을 주입받아 테스트 가능하게 만든다.

```java
public class MarketSessionService {

	private final Clock clock;

	public MarketSessionService(final Clock clock) {
		this.clock = clock;
	}

	public boolean isMarketOpen() {
		LocalDateTime now = LocalDateTime.now(clock);
		return isOpenTime(now);
	}
}
```

테스트에서는 고정 시간을 사용한다.

```java

@Test
void 미국_정규장_시간에는_거래_가능하다() {
	/* given */
	Clock clock = Clock.fixed(
		Instant.parse("2026-06-27T14:00:00Z"),
		ZoneOffset.UTC
	);

	MarketSessionService service = new MarketSessionService(clock);

	/* when */
	boolean result = service.isMarketOpen();

	/* then */
	assertThat(result).isTrue();
}
```

---

### 11.2 `Thread.sleep()`을 사용하지 않는다

비동기 테스트에서 `Thread.sleep()`은 테스트를 느리고 불안정하게 만든다.

피해야 하는 예시:

```java
Thread.sleep(3_000);

assertThat(result).

isTrue();
```

권장 방법:

- Awaitility
- CountDownLatch
- CompletableFuture
- 이벤트 수신 대기 API
- Spring Modulith Scenario
- 테스트 전용 동기화 훅

---

## 12. 통합 테스트 및 Testcontainers 기준

### 12.1 운영 환경과 차이가 큰 의존성은 Testcontainers로 검증한다

다음 기술은 가능하면 실제와 동일한 종류의 컨테이너를 사용한다.

- PostgreSQL
- MySQL
- Redis
- Kafka
- RabbitMQ
- Elasticsearch
- LocalStack 기반 S3, SQS
- MongoDB

```java

@Testcontainers(disabledWithoutDocker = true)
@SpringBootTest
class StockOrderPersistenceIntegrationTest {

	@Container
	static PostgreSQLContainer postgresql =
		new PostgreSQLContainer("postgres:17-alpine");

	@DynamicPropertySource
	static void configureProperties(
		final DynamicPropertyRegistry registry
	) {
		registry.add(
			"spring.datasource.url",
			postgresql::getJdbcUrl
		);
		registry.add(
			"spring.datasource.username",
			postgresql::getUsername
		);
		registry.add(
			"spring.datasource.password",
			postgresql::getPassword
		);
	}

	@Autowired
	private StockOrderRepository stockOrderRepository;

	@Test
	void 주문을_저장하고_조회한다() {
		/* given */
		StockOrder order = StockOrderFixture.completedBuyOrder();

		/* when */
		stockOrderRepository.save(order);

		/* then */
		assertThat(
			stockOrderRepository.findByOrderId(order.getOrderId())
		).isPresent();
	}
}
```

---

### 12.2 H2 사용 범위를 제한한다

H2는 빠른 Repository 테스트에 사용할 수 있다.

다만 다음 상황에서는 운영 DB와 동일한 DB 엔진 기반의 Testcontainers 테스트를 추가한다.

- Native Query 사용
- PostgreSQL JSONB, Array, Enum 사용
- MySQL 전용 함수 사용
- Lock 또는 격리 수준 검증
- 복잡한 날짜 함수 사용
- 인덱스 성능과 실행 계획이 중요한 조회
- 운영 DB의 제약 조건 검증

---

## 13. 금융 및 주문 도메인 필수 테스트 케이스

주문, 잔고, 리포트, 외부 증권사 API 등 금융 도메인은 일반 CRUD보다 실패 시 영향이 크므로 아래 항목을 우선 검증한다.

### 13.1 주문

- 정상 매수 주문
- 정상 매도 주문
- 주문 수량 0
- 주문 금액 0
- 음수 수량
- 음수 금액
- 주문 가능 잔고 부족
- 보유 수량 부족
- 거래 정지 종목
- 장 운영 시간 외 주문
- 지원하지 않는 주문 유형
- 중복 주문 요청
- 외부 증권사 주문 실패
- 주문 상태 조회 실패
- 주문 완료 이벤트 발행
- 주문 취소
- 부분 체결
- 주문 상태 전이 오류

---

### 13.2 계좌 및 잔고

- 입금
- 출금
- 출금 가능 금액 부족
- 예약 주문 금액 반영
- 수수료 반영
- 환율 변동 반영
- 통화 불일치
- 잔고 동시성 문제
- 중복 출금 요청
- 계좌 조회 API 실패
- 만료된 인증 토큰 갱신

---

### 13.3 AI 의견 및 의사결정

- AI 의견 정상 수신
- AI 응답 누락
- AI 응답 형식 오류
- AI API 타임아웃
- AI 의견이 매수 조건을 만족하는 경우
- AI 의견이 매도 조건을 만족하는 경우
- AI 의견이 중립인 경우
- AI 의견과 내부 리스크 정책이 충돌하는 경우
- 동일 입력에 대한 리포트 생성 가능 여부
- AI 결과를 주문 근거로 저장하는지 여부

---

### 13.4 리포트

- 거래 완료 후 리포트 생성
- 리포트 생성 실패 시 주문 자체는 유지되는지 여부
- Markdown 생성
- PDF 변환
- 이미지 변환
- 파일 저장
- Discord 또는 Telegram 전송
- 전송 실패 재시도
- 중복 전송 방지
- 민감한 계좌번호, 토큰, 개인정보 마스킹

---

## 14. 버그 수정 테스트 원칙

운영 또는 개발 환경에서 발견된 버그는 원칙적으로 아래 순서를 따른다.

```text
1. 버그를 재현하는 실패 테스트 작성
2. 테스트가 실제로 실패하는지 확인
3. 최소 수정으로 테스트 통과
4. 관련 회귀 테스트 추가
5. 전체 테스트 실행
```

버그 수정만 하고 테스트를 추가하지 않는 경우, 같은 문제가 다시 발생할 가능성이 높다.

```java

@Test
void 주문_금액이_수수료를_포함한_잔고를_초과하면_주문할_수_없다() {
	/* given */
	Account account = Account.of(Money.won(100_000));
	BuyStockCommand command = new BuyStockCommand(
		"AAPL",
		1,
		Money.won(99_500)
	);

	/* when & then */
	assertThatThrownBy(() -> account.validateOrder(command, Money.won(1_000)))
		.isInstanceOf(InsufficientBalanceException.class);
}
```

---

## 15. 테스트 안티패턴

### 15.1 테스트가 구현 세부사항에 과도하게 결합된 경우

문제:

- 리팩터링만 해도 테스트가 깨진다.
- 테스트가 기능 검증보다 내부 호출 순서 검증에 집중한다.

개선:

- 반환값, 상태 변화, 이벤트, 외부 계약을 우선 검증한다.
- 내부 메서드 호출 검증은 정말 중요한 협력자에만 제한한다.

---

### 15.2 `@SpringBootTest`를 모든 테스트에 사용하는 경우

문제:

- 테스트 실행 시간이 느려진다.
- 실패 원인 파악이 어려워진다.
- 불필요한 Bean과 외부 의존성이 로딩된다.

개선:

| 대상                  | 권장 테스트                           |
|---------------------|----------------------------------|
| Domain              | 순수 JUnit Test                    |
| Application Service | Mockito 기반 단위 테스트                |
| Controller          | `@WebMvcTest`                    |
| Repository          | `@DataJpaTest` 또는 Testcontainers |
| 모듈                  | `@ApplicationModuleTest`         |
| 전체 흐름               | 최소한의 `@SpringBootTest`           |

---

### 15.3 테스트 간 상태를 공유하는 경우

문제:

- 실행 순서에 따라 테스트가 실패한다.
- 병렬 실행 시 실패할 수 있다.
- 로컬에서는 성공하지만 CI에서 실패할 수 있다.

개선:

- 각 테스트는 독립적으로 실행 가능해야 한다.
- 테스트 데이터는 매 테스트마다 초기화한다.
- 공유 DB를 사용한다면 `@Transactional`, 데이터 정리, 컨테이너 초기화 전략을 사용한다.

---

### 15.4 테스트에서 너무 많은 Mock을 사용하는 경우

문제:

- 실제 협력 관계와 달라질 수 있다.
- 테스트가 구현 구조를 복제한다.
- 테스트 코드가 프로덕션 코드보다 복잡해진다.

개선:

- Domain 객체는 실제 객체를 사용한다.
- Application Service는 Port만 Mock한다.
- DB, Redis, Kafka 등 기술 통합 위험이 큰 부분은 Testcontainers 테스트를 추가한다.

---

### 15.5 커버리지 수치만 목표로 하는 경우

문제:

- 의미 없는 getter, setter 테스트가 늘어난다.
- 중요한 예외 및 경계 조건이 빠질 수 있다.
- 커버리지가 높아도 버그를 막지 못할 수 있다.

개선:

- 커버리지는 품질 신호 중 하나로만 사용한다.
- 핵심 정책, 예외, 경계값, 상태 전이, 외부 실패를 우선 테스트한다.
- 새로 작성한 비즈니스 로직에는 충분한 테스트가 함께 추가되었는지 코드 리뷰에서 확인한다.

---

## 16. 테스트 패키지 구조

프로덕션 패키지 구조를 테스트에서도 최대한 동일하게 유지한다.

```text
src
├── main
│   └── java
│       └── kr.ai.tomas
│           ├── trading
│           │   ├── domain
│           │   ├── application
│           │   └── adapter
│           ├── stock
│           └── report
└── test
    └── java
        └── kr.ai.tomas
            ├── trading
            │   ├── domain
            │   ├── application
            │   └── adapter
            ├── stock
            ├── report
            └── support
                ├── fixture
                ├── mock
                └── container
```

예시:

```text
src/main/java/kr/ai/tomas/trading/application/service/BuyStockService.java

src/test/java/kr/ai/tomas/trading/application/service/BuyStockServiceTest.java
```

---

## 17. 테스트 클래스 명명 규칙

| 대상                  | 테스트 클래스명                       |
|---------------------|--------------------------------|
| Domain 객체           | `MoneyTest`, `StockOrderTest`  |
| Application Service | `BuyStockServiceTest`          |
| Controller          | `StockOrderControllerTest`     |
| Repository          | `StockOrderJpaRepositoryTest`  |
| 외부 API Adapter      | `TossAccountAdapterTest`       |
| 모듈 통합               | `TradingModuleIntegrationTest` |
| 전체 통합               | `StockOrderIntegrationTest`    |
| E2E                 | `StockOrderE2ETest`            |

테스트 클래스는 반드시 대상 클래스 또는 검증 범위를 명확하게 표현해야 한다.

---

## 18. CI 품질 게이트

Pull Request 생성 전과 CI 환경에서 다음 항목을 검증한다.

### 필수 검증

- 전체 단위 테스트 성공
- 모듈 구조 검증 성공
- 변경된 기능에 대한 테스트 추가
- 컴파일 성공
- 정적 분석 성공
- 핵심 통합 테스트 성공
- 테스트가 외부 환경에 의존하지 않고 재현 가능함
- 민감 정보가 테스트 코드 또는 로그에 포함되지 않음

### Pull Request 체크리스트

```markdown
### ✅ 테스트 체크리스트

- [ ] 신규 또는 변경된 비즈니스 규칙에 대한 테스트를 추가했습니다.
- [ ] 정상 케이스를 검증했습니다.
- [ ] 예외 또는 실패 케이스를 검증했습니다.
- [ ] 경계값을 검증했습니다.
- [ ] 외부 API 또는 DB 연동 변경 시 통합 테스트를 추가했습니다.
- [ ] 테스트가 독립적으로 실행됩니다.
- [ ] `./gradlew test`가 성공합니다.
- [ ] Spring Modulith 구조 검증이 성공합니다.
- [ ] 테스트 코드에 불필요한 `lenient()` 또는 `Thread.sleep()`이 없습니다.
- [ ] 민감 정보가 테스트 Fixture, 로그, Assertion에 포함되지 않았습니다.
```

---

## 19. 코드 리뷰 체크리스트

리뷰어는 아래 항목을 확인한다.

### 테스트 의도

- 테스트 이름만 읽어도 요구사항을 이해할 수 있는가?
- 하나의 테스트가 하나의 행동만 검증하는가?
- Given - When - Then 구조가 명확한가?
- 정상, 경계, 실패 흐름이 충분한가?

### 설계 품질

- 테스트하기 어려운 구조 때문에 Mock이 과도하게 증가하지 않았는가?
- 시간, UUID, 외부 호출이 추상화되어 있는가?
- 도메인 규칙이 Controller 또는 Adapter에 섞이지 않았는가?
- Port와 Adapter 경계가 지켜졌는가?

### 안정성

- 테스트 실행 순서에 의존하지 않는가?
- 랜덤값, 현재 시간, 외부 네트워크에 직접 의존하지 않는가?
- `Thread.sleep()`을 사용하지 않는가?
- 테스트가 불필요하게 느리지 않은가?

### 금융 도메인 특성

- 금액, 수량, 수수료, 세금, 환율의 경계값을 검증했는가?
- 중복 주문 및 멱등성을 고려했는가?
- 외부 증권사 API 실패를 고려했는가?
- 주문 상태 전이를 검증했는가?
- 민감 정보가 노출되지 않는가?

---

## 20. 참고 표준 및 권장 자료

본 가이드는 아래 자료와 도구의 권장 방식을 참고하여 작성한다.

- Kent Beck, *Test-Driven Development: By Example*
- Martin Fowler, *Test Driven Development*
- Martin Fowler, *Self Testing Code*
- Martin Fowler, *The Practical Test Pyramid*
- JUnit User Guide
- AssertJ Documentation
- Mockito Documentation
- Spring Framework Testing Reference
- Spring Boot Testing Reference
- Spring Security Test Reference
- Testcontainers Guides
- Spring Modulith Testing Reference
- Google Testing Blog
- xUnit Test Patterns
- Growing Object-Oriented Software, Guided by Tests

---

## 21. 최종 원칙

```text
테스트는 기능 구현 이후에 작성하는 부가 작업이 아니다.
테스트는 요구사항을 명확하게 만들고,
설계를 개선하며,
변경을 안전하게 만드는 개발 과정의 일부다.
```

```text
작은 실패 테스트를 먼저 작성하고,
최소 구현으로 통과시키며,
테스트를 안전망으로 삼아 설계를 개선한다.
```
