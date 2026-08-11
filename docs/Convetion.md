# **프로젝트 코드 컨벤션**

> 본 프로젝트는 기본적인 코드 스타일, 들여쓰기, 공백, 줄 바꿈, 중괄호, 주석 작성 방식 등은 네이버 Java 코드 컨벤션을 기본 기준으로 따른다.

# **1. 목적**

본 컨벤션은 코드의 일관성, 가독성, 유지보수성 및 테스트 용이성을 높이기 위해 정의한다.

모든 개발자는 기능 구현 시 본 문서를 우선적으로 따른다.
 컨벤션보다 중요한 것은 “읽기 쉬운 코드”이며, 예외가 필요한 경우에는 코드 리뷰를 통해 합의한다.

------

# **2. 클래스 명명 규칙**

## **2.1 계층별 클래스 접미사**

| **역할**                | **접미사**          | **예시**                      |
| ----------------------- | ------------------- | ----------------------------- |
| 외부 요청을 받는 진입점 | `Controller`        | `StockOrderController`        |
| 비즈니스 로직 처리      | `Service`           | `StockOrderService`           |
| DB 접근 및 영속성 처리  | `Repository`        | `StockOrderRepository`        |
| 요청 DTO                | `Request`           | `StockOrderRequest`           |
| 응답 DTO                | `Response`          | `StockOrderResponse`          |
| 예외 처리               | `Exception`         | `StockOrderNotFoundException` |
| 설정 클래스             | `Config`            | `WebClientConfig`             |
| 공통 유틸리티           | `Utils` 또는 `Util` | `DateTimeUtils`               |
| 외부 API 연동           | `Client`            | `BrokerApiClient`             |
| 스케줄링 또는 배치      | `Scheduler`, `Job`  | `MarketReportScheduler`       |

## **2.2 클래스 역할 분리**

각 클래스는 하나의 명확한 책임만 가진다.

```text
Controller
    → 요청 수신, 요청 DTO 검증, 응답 반환

Service
    → 비즈니스 규칙 및 처리 흐름 담당

Repository
    → 데이터 조회, 저장, 수정, 삭제 담당

Client
    → 외부 증권사 API, AI API 등 외부 시스템 호출 담당
```

다음 책임을 한 클래스에 혼합하지 않는다.

- Controller에서 비즈니스 로직 처리
- Service에서 SQL 직접 작성
- Repository에서 외부 API 호출
- DTO에서 비즈니스 로직 처리
- Entity를 외부 응답으로 직접 반환

------

# **3. 패키지 구조**

패키지는 기능 중심으로 구성한다.

```text
com.tomas.project
 ├── global
 │   ├── config
 │   ├── exception
 │   ├── response
 │   └── util
 │
 ├── stock
 │   ├── controller
 │   ├── service
 │   ├── repository
 │   ├── domain
 │   ├── dto
 │   │   ├── request
 │   │   └── response
 │   └── client
 │
 ├── report
 │   ├── controller
 │   ├── service
 │   ├── repository
 │   ├── domain
 │   ├── dto
 │   └── scheduler
 │
 └── ai
     ├── service
     ├── client
     └── dto
```

기능이 커질수록 `controller`, `service`, `repository` 중심의 전체 계층 패키지보다 기능 단위 패키지를 우선한다.

------

# **4. 함수 명명 규칙**

## **4.1 기본 원칙**

함수명은 **영어로 작성**하고 Java 표준인 lowerCamelCase를 사용한다.

함수명만 읽어도 다음 내용을 알 수 있어야 한다.

- 무엇을 하는가
- 어떤 대상을 처리하는가
- 결과가 무엇인가

```java
public StockOrderResponse buyStock(...)
public StockOrderResponse sellStock(...)
public MarketReportResponse createMarketReport(...)
public HoldingResponse findHoldings(...)
```

## **4.2 함수명 작성 규칙**

함수명은 행위를 나타내는 영어 동사로 시작한다.

| **목적**  | **권장 표현**                  |
| --------- | ------------------------------ |
| 단건 조회 | `find`, `get`                  |
| 목록 조회 | `findAll`, `find...List`       |
| 생성      | `create`                       |
| 저장      | `save`                         |
| 수정      | `update`                       |
| 삭제      | `delete`                       |
| 검증      | `validate`                     |
| 확인      | `check`, `is`, `has`, `can`    |
| 변환      | `convert`, `to`, `from`        |
| 계산      | `calculate`                    |
| 발행      | `publish`                      |
| 전송      | `send`                         |

```java
public OrderResponse createOrder(...)
public void validateOrderAvailability(...)
private BigDecimal calculateOrderAmount(...)
private ReportResponse convertToReportResponse(...)
```

## **4.3 피해야 하는 함수명**

의미가 모호한 이름은 사용하지 않는다.

```java
// 잘못된 예시
process()
handle()
execute()
run()
doSomething()
check()
data()
test()

// 권장 예시
processOrder()
validateBuyingPower()
findAiInvestmentOpinion()
createMarketReport()
```

## **4.4 JavaDoc 작성 규칙**

직접 선언하는 모든 함수에는 JavaDoc을 작성한다. JavaDoc에는 함수의 책임을 명확히 설명하고, 입력과 반환값 및 발생 가능한 예외가 있으면 함께 기록한다.

```java
/**
 * 요청한 증권 계좌와 통화의 현금 기준 매수 가능 금액을 조회합니다.
 *
 * @param command 잔액 조회 조건
 * @return 현금 기준 매수 가능 금액
 * @throws AccountNotFoundException 증권 계좌가 존재하지 않는 경우
 */
public BalanceResult findBalance(final FindBalanceCommand command) {
    return brokerBalancePort.findBalance(command);
}
```

`@Override` 함수도 상위 계약만으로 구체적인 동작을 충분히 알 수 없다면 구현체의 책임을 설명하는 JavaDoc을 작성한다.

------

# **5. 함수 깊이 규칙**

모든 함수의 조건문 및 반복문 깊이는 **1 depth 이하**로 제한한다.

```java
// 권장
public void processOrder(final OrderRequest request) {
    validateOrderRequest(request);

    if (isOrderUnavailable(request)) {
        throw new OrderNotAvailableException();
    }

    saveOrder(request);
}
// 금지
public void processOrder(final OrderRequest request) {
    if (request != null) {
        if (request.isBuy()) {
            if (hasSufficientBalance(request)) {
                saveOrder(request);
            }
        }
    }
}
```

중첩 조건문이 필요할 경우 다음 방식을 우선 사용한다.

- Guard Clause를 사용하여 빠르게 반환한다.
- 조건 판단을 별도 함수로 추출한다.
- 조건별 처리 객체를 분리한다.
- Enum 또는 전략 패턴을 사용한다.
- 반복문 내부 조건을 별도 함수로 분리한다.

```java
public void processOrder(final OrderRequest request) {
    validateOrderRequest(request);

    if (isBuyOrder(request)) {
        processBuyOrder(request);
        return;
    }

    processSellOrder(request);
}
```

------

# **6. 함수 길이 규칙**

함수는 **주석과 빈 줄을 제외하고 최대 30줄**을 원칙으로 한다.

```text
권장: 10 ~ 20줄
허용: 최대 30줄
30줄 초과: 함수 분리 또는 객체 분리를 검토한다.
```

다음 상황에서는 함수 분리를 우선 검토한다.

- 하나의 함수에서 조회, 검증, 계산, 저장을 모두 수행하는 경우
- 조건문이 많아지는 경우
- 같은 로직이 반복되는 경우
- 함수명을 한 문장으로 표현하기 어려운 경우
- 테스트 케이스가 지나치게 많아지는 경우

```java
// 권장
public OrderResponse createOrder(final OrderRequest request) {
    validateOrderRequest(request);

    final Stock stock = findStock(request.stockCode());
    final Order order = createOrder(request, stock);

    saveOrder(order);

    return convertToOrderResponse(order);
}
```

------

# **7. Controller 규칙**

## **7.1 Controller 책임**

Controller는 다음 역할만 담당한다.

- HTTP 요청 수신
- Request DTO 변환
- 요청값 검증
- Service 호출
- Response DTO 반환
- HTTP 상태 코드 결정

Controller는 비즈니스 판단을 직접 처리하지 않는다.

```java
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/orders")
public class StockOrderController {

    private final StockOrderService stockOrderService;

    @PostMapping
    public ResponseEntity<StockOrderResponse> createOrder(
        @Valid @RequestBody final StockOrderRequest request
    ) {
        final StockOrderResponse response = stockOrderService.createOrder(request);

        return ResponseEntity.ok(response);
    }
}
```

## **7.2 Controller 금지 사항**

- Repository 직접 호출
- 복잡한 조건문 작성
- Entity 직접 반환
- 외부 API 직접 호출
- 비즈니스 규칙 직접 구현
- 트랜잭션 처리

------

# **8. Service 규칙**

## **8.1 Service 책임**

Service는 비즈니스 규칙과 처리 흐름을 담당한다.

```java
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class StockOrderService {

    private final StockOrderRepository stockOrderRepository;

    @Transactional
    public StockOrderResponse createOrder(final StockOrderRequest request) {
        validateOrderRequest(request);

        final StockOrder order = StockOrder.create(request);
        final StockOrder savedOrder = stockOrderRepository.save(order);

        return StockOrderResponse.from(savedOrder);
    }
}
```

## **8.2 트랜잭션 규칙**

조회 함수에는 기본적으로 다음을 사용한다.

```java
@Transactional(readOnly = true)
```

데이터 변경 함수에는 다음을 사용한다.

```java
@Transactional
```

트랜잭션 범위는 Service에 둔다.

```text
Controller: 트랜잭션 선언 금지
Repository: 트랜잭션 책임 최소화
Service: 트랜잭션 시작과 종료 담당
```

------

# **9. Repository 규칙**

Repository는 DB 접근만 담당한다.

```java
public interface StockOrderRepository extends JpaRepository<StockOrder, Long> {

    List<StockOrder> findAllByUserId(Long userId);

    Optional<StockOrder> findByIdAndUserId(Long orderId, Long userId);
}
```

Repository에서는 다음을 금지한다.

- 비즈니스 판단
- 외부 API 호출
- DTO 조합 로직
- 복잡한 데이터 검증
- 파일 생성
- AI 호출

조회 성능이 중요한 경우에는 조회 전용 Repository 또는 Query Repository를 분리한다.

```text
StockOrderRepository
    → 기본 저장 및 단순 조회

StockOrderQueryRepository
    → 복잡한 조인, 통계, 집계, 리포트용 조회
```

------

# **10. DTO 규칙**

## **10.1 요청 DTO**

외부 요청을 받는 DTO는 반드시 `Request`로 끝난다.

```java
public record StockOrderRequest(
    @NotBlank String stockCode,
    @NotNull OrderType orderType,
    @Positive BigDecimal quantity
) {
}
```

## **10.2 응답 DTO**

외부 응답으로 반환하는 DTO는 반드시 `Response`로 끝난다.

```java
public record StockOrderResponse(
    Long orderId,
    String stockCode,
    String orderStatus
) {

    public static StockOrderResponse from(final StockOrder order) {
        return new StockOrderResponse(
            order.getId(),
            order.getStockCode(),
            order.getStatus().name()
        );
    }
}
```

## **10.3 DTO 공통 원칙**

- Request와 Response를 분리한다.
- Entity를 API 응답으로 직접 반환하지 않는다.
- DTO는 가능하면 불변 객체로 작성한다.
- Java 17 이상 환경에서는 단순 DTO에 `record` 사용을 권장한다.
- DTO 내부에는 복잡한 비즈니스 로직을 작성하지 않는다.
- DTO 변환 로직은 `from`, `of`, `toEntity` 등 명확한 이름을 사용한다.

------

# **11. 테스트 코드 규칙**

## **11.1 테스트 함수명**

테스트 함수명은 **한글로 작성**한다.

`@DisplayName`은 함수명으로 의미 전달이 어려운 경우에만 최소한으로 사용한다.

```java
@Test
void 정상적인매수주문을생성한다() {
    /* given */
    /* when */
    /* then */
}
@Test
void 잔고가부족하면매수주문생성에실패한다() {
    /* given */
    /* when */
    /* then */
}
```

## **11.2 테스트 구조**

테스트는 기본적으로 `given - when - then` 구조를 사용한다.

```java
@Test
void 정상적인주문요청이면주문을저장한다() {
    /* given */
    final StockOrderRequest request = createOrderRequest();

    /* when */
    final StockOrderResponse response = stockOrderService.createOrder(request);

    /* then */
    assertThat(response.orderId()).isNotNull();
}
```

## **11.3 테스트 작성 기준**

각 테스트는 하나의 행위만 검증한다.

```text
권장
- 정상 주문을 생성한다.
- 잔고가 부족하면 예외가 발생한다.
- 존재하지 않는 종목이면 예외가 발생한다.

비권장
- 주문 생성, 잔고 차감, AI 의견 조회, 리포트 저장을 한 테스트에서 모두 검증한다.
```

## **11.4 테스트 이름 구성**

테스트 함수명은 다음 구조를 권장한다.

```text
[조건]하면 [결과]한다
void 정상적인요청이면주문을생성한다()
void 존재하지않는종목이면예외가발생한다()
void AI의견조회에실패하면주문을실행하지않는다()
void 장시작전이면미국시장리포트를생성한다()
```

------

# **12. 예외 처리 규칙**

예외는 의미 있는 도메인 예외로 작성한다.

```java
public class StockNotFoundException extends RuntimeException {
}
public class InsufficientBalanceException extends RuntimeException {
}
```

예외 메시지는 사용자 또는 운영자가 원인을 이해할 수 있도록 작성한다.

```java
throw new StockNotFoundException("존재하지 않는 종목입니다. stockCode=" + stockCode);
```

공통 예외 처리는 `@RestControllerAdvice`를 사용한다.

```java
@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler(StockNotFoundException.class)
    public ResponseEntity<ErrorResponse> handleStockNotFoundException(
        final StockNotFoundException exception
    ) {
        return ResponseEntity
            .status(HttpStatus.NOT_FOUND)
            .body(ErrorResponse.of(exception.getMessage()));
    }
}
```

------

# **13. 주석 규칙**

주석은 “무엇을 하는지”보다 “왜 그렇게 하는지”를 작성한다.

```java
// 비권장: 코드만 읽어도 알 수 있는 내용
// 주문을 저장한다.
stockOrderRepository.save(order);
// 권장: 정책 또는 의도를 설명하는 내용
// 증권사 API의 일시적 장애로 인해 최대 3회까지 재시도한다.
```

주석으로 복잡한 코드를 설명하기보다, 함수와 변수 이름을 개선한다.

------

# **14. 변수 규칙**

변수명은 의미가 드러나도록 작성한다.

```java
// 비권장
String a;
String data;
List<Stock> list;

// 권장
String stockCode;
String brokerAccessToken;
List<StockHolding> holdings;
```

Boolean 변수는 상태가 드러나도록 작성한다.

```java
boolean isMarketOpen;
boolean hasSufficientBalance;
boolean canPlaceOrder;
```

상수는 `UPPER_SNAKE_CASE`로 작성한다.

```java
private static final int MAX_RETRY_COUNT = 3;
private static final Duration ORDER_TIMEOUT = Duration.ofSeconds(5);
```

------

# **15. 접근 제어자 규칙**

접근 범위는 가능한 좁게 유지한다.

```text
public
    → 외부 계층 또는 다른 패키지에서 반드시 호출해야 하는 경우

protected
    → 상속 확장을 위해 필요한 경우에만 사용

package-private
    → 같은 패키지 내 협력이 필요한 경우

private
    → 기본값으로 우선 고려
```

모든 필드는 기본적으로 `private final`을 사용한다.

```java
private final StockOrderRepository stockOrderRepository;
```

------

# **16. 의존성 주입 규칙**

의존성 주입은 생성자 주입만 사용한다.

```java
@RequiredArgsConstructor
@Service
public class StockOrderService {

    private final StockOrderRepository stockOrderRepository;
}
```

다음 방식은 사용하지 않는다.

```java
@Autowired
private StockOrderRepository stockOrderRepository;
```

------

# **17. 로그 규칙**

로그에는 민감정보를 포함하지 않는다.

다음 정보는 로그에 남기지 않는다.

- 비밀번호
- 액세스 토큰
- API Secret
- 주민등록번호
- 계좌번호 전체
- 개인정보 전체
- 주문 인증 정보

로그 레벨은 다음 기준으로 사용한다.

| **레벨** | **사용 기준**                      |
| -------- | ---------------------------------- |
| `DEBUG`  | 개발 및 상세 흐름 확인             |
| `INFO`   | 정상적인 주요 이벤트               |
| `WARN`   | 복구 가능하거나 주의가 필요한 상황 |
| `ERROR`  | 즉시 확인이 필요한 오류            |

```java
log.info("주문 생성 요청을 처리합니다. userId={}, stockCode={}", userId, stockCode);
log.warn("증권사 API 응답이 지연됩니다. stockCode={}", stockCode);
log.error("주문 생성에 실패했습니다. userId={}, stockCode={}", userId, stockCode, exception);
```

테스트에서는 입력, 기대값, 실제 결과와 주요 상태를 `DEBUG` 또는 `INFO` 로그로 적극적으로 남겨 실패 원인을 쉽게 추적한다. 단, Assertion을 로그로 대체하지 않으며 액세스 토큰, Secret, 전체 계좌번호 등 민감정보는 테스트 로그에도 남기지 않는다.

```java
log.info("Testing balance lookup. broker={}, currency={}", broker, currency);
log.info("Balance lookup completed. expected={}, actual={}", expected, actual);
```

------

# **18. 외부 API 호출 규칙**

외부 증권사 API, AI API, 알림 API 호출은 반드시 `Client` 계층에서 담당한다.

```text
Service
    → 업무 흐름과 정책 결정

Client
    → HTTP 요청, 응답 파싱, 타임아웃, 재시도 처리
```

외부 API 호출에는 다음을 고려한다.

- 연결 타임아웃
- 응답 타임아웃
- 재시도 정책
- 실패 시 대체 처리
- API 응답 검증
- 호출 이력 로그
- 중복 주문 방지
- 멱등성 보장

------

# **19. 코드 리뷰 체크리스트**

코드 리뷰 시 다음 항목을 확인한다.

```text
[ ] 클래스 역할이 명확한가?
[ ] Controller, Service, Repository 책임이 섞이지 않았는가?
[ ] Request와 Response DTO가 분리되었는가?
[ ] 함수 길이가 30줄 이하인가?
[ ] 조건문과 반복문의 깊이가 1 depth 이하인가?
[ ] Guard Clause를 적절히 사용했는가?
[ ] 중복 코드가 존재하지 않는가?
[ ] 트랜잭션 위치가 Service에 적절히 선언되었는가?
[ ] Entity가 외부로 직접 노출되지 않는가?
[ ] 예외가 의미 있게 정의되었는가?
[ ] 민감정보가 로그에 포함되지 않았는가?
[ ] 정상, 실패, 경계 조건 테스트가 작성되었는가?
```

------

# **20. 핵심 규칙 요약**

```text
1. 외부 호출 클래스는 Controller로 끝낸다.
2. 비즈니스 로직 클래스는 Service로 끝낸다.
3. DB 접근 클래스는 Repository로 끝낸다.
4. 요청 DTO는 Request로 끝낸다.
5. 응답 DTO는 Response로 끝낸다.
6. 함수명은 영어 lowerCamelCase로 작성한다.
7. 테스트 함수명은 한글로 작성한다.
8. @DisplayName 사용은 최소화한다.
9. 조건문과 반복문의 깊이는 1 depth 이하로 제한한다.
10. 함수는 주석 및 빈 줄 제외 최대 30줄로 제한한다.
11. Controller는 요청과 응답만 처리한다.
12. Service는 비즈니스 로직과 트랜잭션을 담당한다.
13. Repository는 DB 접근만 담당한다.
14. Entity는 외부 응답으로 직접 반환하지 않는다.
15. 의존성 주입은 생성자 주입만 사용한다.
16. 민감정보는 로그에 남기지 않는다.
17. 모든 핵심 비즈니스 로직은 테스트 코드로 검증한다.
18. 직접 선언하는 모든 함수에 JavaDoc을 작성한다.
19. 테스트의 주요 입력과 결과를 안전한 로그로 확인할 수 있게 한다.
20. 이벤트 추적 식별자는 의미 단위 접근 함수를 통해 조회한다.
```

# **21. 전략 패턴 규칙**

서로 다른 조건 또는 유형에 따라 처리 방식이 달라지는 경우 전략 패턴을 사용한다.

전략 패턴은 `if-else`, `switch`문이 지속적으로 증가하거나 새로운 처리 유형이 자주 추가될 가능성이 있는 경우에 적용한다.

## **21.1 패키지 위치**

전략 패턴 관련 클래스는 공통 `pattern` 패키지가 아닌, 해당 기능 패키지 내부의 `strategy` 패키지에 위치한다.

```text
stock
 ├── service
 ├── strategy
 │   ├── StockOrderStrategy
 │   ├── StockOrderStrategyService
 │   ├── BuyOrderStrategyService
 │   └── SellOrderStrategyService
 └── repository
```

## **21.2 역할 분리**

| **역할**             | **책임**                                         |
| -------------------- | ------------------------------------------------ |
| Strategy 인터페이스  | 전략 구현체가 따라야 하는 공통 규약 정의         |
| StrategyService      | 요청에 맞는 전략을 선택하고 실행                 |
| 개별 StrategyService | 각 유형별 비즈니스 로직 처리                     |
| 일반 Service         | 전체 업무 흐름을 제어하고 StrategyService에 위임 |
| Controller           | 요청 수신 및 응답 반환                           |

## **21.3 호출 구조**

```text
Controller
    → Service
        → StrategyService
            → 개별 StrategyService
                → Repository 또는 Client
```

## **21.4 명명 규칙**

전략 인터페이스는 `Strategy`로 끝낸다.

```java
public interface StockOrderStrategy {
}
```

전략을 선택하고 실행하는 클래스는 `StrategyService`로 끝낸다.

```java
public class StockOrderStrategyService {
}
```

개별 전략 구현체는 `[전략명]StrategyService`로 끝낸다.

```java
public class BuyOrderStrategyService implements StockOrderStrategy {
}

public class SellOrderStrategyService implements StockOrderStrategy {
}
```

## **21.5 적용 기준**

다음 상황에서는 전략 패턴 적용을 우선 검토한다.

- 주문 유형에 따라 처리 방식이 달라지는 경우
- 리포트 종류에 따라 생성 로직이 달라지는 경우
- 증권사별 주문 API 호출 방식이 다른 경우
- AI 분석 유형에 따라 프롬프트와 결과 처리 방식이 다른 경우
- 알림 채널별 전송 방식이 다른 경우
- 조건문 또는 switch 문이 계속 증가하는 경우

## **21.6 금지 사항**

- StrategyService에 각 전략의 실제 비즈니스 로직을 작성하지 않는다.
- 전략 구현체 내부에서 다른 전략 구현체를 직접 호출하지 않는다.
- Controller가 StrategyService를 직접 호출하지 않는다.
- Strategy 구현체가 Controller 또는 다른 도메인의 Repository에 직접 의존하지 않는다.
- 단순히 if 문 한 번으로 끝나는 로직에 전략 패턴을 과도하게 사용하지 않는다.

예시 구조는 다음과 같다.

```mermaid
flowchart TD
    Controller["StockOrderController"]
    Service["StockOrderService"]
    StrategyService["StockOrderStrategyService<br/>전략 선택 및 실행"]

    BuyStrategy["BuyOrderStrategyService"]
    SellStrategy["SellOrderStrategyService"]

    Repository["StockOrderRepository"]
    Client["BrokerApiClient"]

    Database[("Database")]
    ExternalApi["증권사 API"]

    Controller --> Service
    Service --> StrategyService

    StrategyService -->|매수 주문| BuyStrategy
    StrategyService -->|매도 주문| SellStrategy

    BuyStrategy --> Repository
    BuyStrategy --> Client

    SellStrategy --> Repository
    SellStrategy --> Client

    Repository --> Database
    Client --> ExternalApi
```

# **22. 파일 마지막 공백 규칙**

코드 파일의 마지막 문장 또는 닫는 중괄호 뒤에는 빈 줄이나 공백을 추가하지 않는다.

파일은 마지막 코드 줄 직후 하나의 EOF 개행으로 종료하고, 그 이후에 추가 개행을 두지 않는다. 각 줄 끝에도 불필요한 공백이나 탭을 남기지 않는다.

```java
class Any {
}
```

다음과 같이 마지막 닫는 중괄호 뒤에 빈 줄이 존재하는 형식은 사용하지 않는다.

------

# **23. 이벤트 추적 정보 접근 규칙**

이벤트의 원거래 ID, 트랜잭션 ID 및 트랜잭션 순번은 호출부에서 내부 객체 구조를 연속으로 탐색하지 않고 의미 단위 접근 함수를 통해 조회한다.

## **23.1 TraceableEvent 접근 규칙**

`TraceableEvent`를 구현한 이벤트와 Command에서는 다음 기본 함수를 사용한다.

| **조회 대상**      | **권장 함수**                   |
| ------------------ | ------------------------------- |
| 원거래 ID 객체     | `traceOrgEventId()`             |
| 트랜잭션 ID 객체   | `traceTrzEventId()`             |
| 원거래 ID 문자열   | `traceOrgEventIdValue()`        |
| 트랜잭션 ID 문자열 | `traceTrzEventIdValue()`        |
| 트랜잭션 순번      | `traceTrzEventSequence()`       |

```java
final String orgEventId = event.traceOrgEventIdValue();
final String trzEventId = event.traceTrzEventIdValue();
final int sequence = event.traceTrzEventSequence();
```

다음과 같이 추적 객체의 내부 구조를 호출부에 노출하지 않는다.

```java
// 사용하지 않는 방식
final String orgEventId = event.trace().orgEventId().value();
final String trzEventId = event.trace().trzEventId().value();
```

추적 정보를 포함하는 이벤트나 Command는 동일한 접근 함수를 중복 선언하지 않고 `TraceableEvent`를 구현하여 기본 함수를 재사용한다.

```java
public record RecordEventExecutionCommand(EventTrace trace) implements TraceableEvent {
}
```

## **23.2 EventTrace 접근 규칙**

`EventTrace` 객체를 직접 보유한 경우에도 식별자의 `value()`까지 연속으로 호출하지 않는다.

```java
final String orgEventId = trace.orgEventIdValue();
final String trzEventId = trace.trzEventIdValue();
final int sequence = trace.trzEventSequence();
```

## **23.3 적용 범위**

이 규칙은 다음 값처럼 하나의 의미를 가지지만 내부 값 객체를 연속으로 탐색해야 하는 이벤트 추적 정보에 적용한다.

- 원거래 ID
- 트랜잭션 ID
- 트랜잭션 순번
- 반복적으로 조회되는 추적 식별자의 단일 값

도메인 계층 구조 자체가 업무 의미를 표현하는 일반 탐색에는 일괄 적용하지 않는다. 예를 들어 `summary.marketValue().krw()`처럼 각 단계가 독립적인 도메인 의미를 가지는 접근은 유지할 수 있다.

편의 접근 함수는 다음 조건을 모두 만족할 때 추가한다.

- 동일한 중첩 접근이 여러 호출부에서 반복된다.
- 호출부가 내부 객체 구조를 알 필요가 없다.
- 반환값이 하나의 명확한 업무 의미를 가진다.
- 함수명이 반환하는 값을 모호하지 않게 설명한다.

## **23.4 테스트 코드 규칙**

운영 코드와 테스트 코드에 동일한 접근 규칙을 적용한다. 테스트에서도 내부 객체 구조를 직접 탐색하지 않고 공개된 의미 단위 접근 함수를 사용하여 실제 사용 방식을 검증한다.
