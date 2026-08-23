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

## **4.4 조건 분기 가독성**

프로덕션 코드의 조건식이 여러 비즈니스 규칙을 조합하거나 한 번에 의미를 파악하기 어려운 경우, 조건을 의도가 드러나는 함수로 분리한다.

- boolean 함수는 가능한 `is`, `has`, `can`으로 시작한다.
- 호출부는 구현 조건보다 비즈니스 의미가 먼저 읽혀야 한다.
- 서로 다른 규칙은 각각의 함수로 나누고 상위 함수에서 조합한다.
- 단순 null 확인, 단일 비교, 한 번만 사용되는 명백한 조건까지 기계적으로 분리하지 않는다.
- 테스트 코드는 이 규칙의 적용 대상에서 제외한다.

```java
if (hasInvalidPrice(orderType, price)) {
	throw new TradingException(ORDER_REQUEST_INVALID);
}

private static boolean hasInvalidPrice(final OrderType orderType, final BigDecimal price) {
	return isInvalidLimitPrice(orderType, price) || isInvalidMarketPrice(orderType, price);
}
```

## **4.5 JavaDoc 작성 규칙**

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

## **4.6 함수 매개변수 개수 규칙**

함수의 직접 매개변수는 최대 2개를 원칙으로 한다. 매개변수가 3개 이상이면 서로 관련된 값을 하나의 불변 Parameter Object로 묶어 호출한다.

계층과 용도에 따라 다음 이름을 우선 사용한다.

| **용도** | **권장 이름** | **예시** |
| -------- | ------------- | -------- |
| 외부 API 입력 | `Request` | `BalanceRequest` |
| UseCase 입력 | `Command` | `FindBalanceCommand` |
| 조회 조건 | `Criteria`, `LookupKey` | `TrzEventLogLookupKey` |
| 내부 실행 상태 | `Context`, `Invocation` | `EventInvocation` |
| 설정 및 테스트 조건 | `Options`, `Settings` | `RetrySettings` |

단순 값 묶음은 Java `record`를 우선 사용하며, 값 검증이나 생성 정책이 필요하면 일반 불변 클래스를 사용한다. Parameter Object를 `Map<String, Object>`나 의미 없는 `Object[]`로 대체하지 않는다.

```java
// 비권장
public BalanceResult findBalance(
    final String accessToken,
    final int accountSequence,
    final Currency currency
) {
    // ...
}

// 권장
public record TossBalanceRequest(
    String accessToken,
    int accountSequence,
    Currency currency
) {
}

public BalanceResult findBalance(final TossBalanceRequest request) {
    // ...
}
```

다음 경우에는 3개 이상의 직접 매개변수를 허용할 수 있다.

- 함수명만으로 각 매개변수의 의미와 조회 조건을 모두 유추할 수 있는 경우
- Spring Data 파생 쿼리처럼 함수명 자체가 계약인 경우
- Framework Override, Callback 등 외부 계약으로 함수 시그니처를 변경할 수 없는 경우

```java
// 함수명에 모든 조회 조건이 포함되므로 허용할 수 있다.
Optional<Order> findByUserIdAndStatusAndOrderType(
    Long userId,
    OrderStatus status,
    OrderType orderType
);
```

예외를 적용할 때는 단순히 함수가 `private`이라는 이유만으로 허용하지 않는다. 함수명과 호출부만 보고 각 값의 역할을 구분할 수 있는지 코드 리뷰에서 확인한다.

생성자는 본 함수 매개변수 규칙과 분리한다. 생성자 인자가 4개 이상이면 Builder를 우선 사용한다. 특히 Request, Response, Command, Result, Entity 등 서로 다른 객체를 변환할 때 대상 객체가 Builder를 제공하면 생성자를 직접 호출하지 않고 Builder를 사용한다. 단, Spring 의존성 주입, 설정 바인딩, JPA 복합키, 단순 값 객체의 생성 계약은 예외로 할 수 있다.

## **4.6 조건문 논리 연산자 줄바꿈 규칙**

`if` 조건에서 `&&` 또는 `||` 논리 연산자가 3개 이상 사용되면 조건을 한 줄에 이어서 작성하지 않는다. 첫 번째 조건은 `if (`와 같은 줄에 작성하고, 이후 조건은 논리 연산자로 시작하는 별도 줄에 작성한다. 닫는 괄호는 마지막 조건 다음의 독립된 줄에 둔다.

```java
// 비권장
if (fileName == null || fileName.isBlank() || contentType == null || contentType.isBlank()) {
    throw new EmailException(EMAIL_ATTACHMENT_INVALID);
}

// 권장
if (fileName == null
    || fileName.isBlank()
    || contentType == null
    || contentType.isBlank()
) {
    throw new EmailException(EMAIL_ATTACHMENT_INVALID);
}
```

논리 연산자가 2개 이하이고 한 줄의 의미가 명확하며 프로젝트의 줄 길이 제한을 넘지 않으면 한 줄로 작성할 수 있다. 다만 조건의 의미가 서로 다르거나 한눈에 읽기 어렵다면 연산자 개수와 관계없이 동일한 줄바꿈 형식을 적용한다.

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

## **7.3 비운영 API 프로필 규칙**

운영 환경에 제공하지 않는 API Controller에는 `@NonProductionProfile`을 사용한다.

```java
@NonProductionProfile
@RestController
public class DevelopmentApiController {
}
```

- Controller에서 `@Profile` 문자열을 직접 선언하지 않는다.
- 활성화할 비운영 환경은 `@NonProductionProfile`의 허용 목록에서 전역 관리한다.
- 운영 안전성을 위해 `@Profile("!prod")`처럼 운영 프로필만 제외하는 조건은 사용하지 않는다.
- 새로운 비운영 환경을 추가하거나 프로필 이름을 변경할 때에는 공통 어노테이션만 수정한다.
- `@NonProductionProfile`과 이를 사용하는 클래스는 별도 단위 테스트를 작성하지 않고 이 컨벤션으로 관리한다.
- 공통 어노테이션은 JaCoCo `**/annotation/**`, 적용 Controller는 `**/*Controller*`, Config는 `**/*Config*` 제외 패턴을 적용한다.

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

### UUID 저장 형식

Java 코드에서는 UUID 타입을 유지하고, 데이터베이스에는 하이픈을 제거한 소문자 32자리 문자열로 저장한다.

- UUID 컬럼은 VARCHAR(32)를 사용한다.
- JPA 엔티티는 UuidWithoutHyphenConverter를 사용하여 UUID와 DB 문자열을 변환한다.
- 애플리케이션과 도메인 계층에 DB 저장 형식 변환 로직을 두지 않는다.
- 직접 SQL로 UUID 컬럼을 조회할 때에는 하이픈 없는 32자리 값을 사용한다.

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

## **17.1 함수 호출 추적 로그**

개발 중 함수 호출 순서, 매개변수, 반환값, 예외와 소요시간을 확인해야 할 때는 `local` 프로필을 사용한다. 운영 기본 프로필에서는 함수 호출 추적 AOP를 생성하지 않는다.

```shell
SPRING_PROFILES_ACTIVE=local ./gradlew bootRun
```

함수 호출 추적을 위해 개별 함수에 어노테이션을 추가하지 않는다. `MethodCallLoggingConfig`가 애플리케이션 서비스와 입·출력 Adapter를 공통으로 추적하며 다음 형식의 `DEBUG` 로그를 기록한다.

```text
METHOD CALL   callId=00000001, sequence=01, depth=0, method=CreatePortfolioReportService.createPortfolioReport, arguments=[brokerCode="TOSS", accountSequence=1]
METHOD RETURN callId=00000001, sequence=01, depth=0, method=CreatePortfolioReportService.createPortfolioReport, result=PortfolioReportRequestResult(requestId="...", status=ACCEPTED), elapsedMs=12.3
```

- `callId`는 하나의 함수 호출 체인을 식별한다.
- `sequence`는 실제 함수 진입 순서를 나타낸다.
- `depth`는 중첩 호출 깊이를 나타내며 최초 호출은 `0`이다.
- 비동기 반환값은 `CompletionStage`가 실제로 완료된 시점에 성공 또는 실패를 기록한다.
- 비밀번호, 토큰, Secret, 인증정보와 전체 계좌번호는 이름을 기준으로 `[MASKED]` 처리한다.
- 컬렉션과 문자열은 로그 크기 제한을 적용하며 임의 객체의 `toString()`을 호출하지 않는다.
- Spring AOP 특성상 Spring Bean 사이의 public 함수 호출만 기록하며 동일 클래스 내부의 자체 호출은 추적하지 않는다.

## **17.2 이벤트 송수신 추적 로그**

`local` 프로필에서는 `eventlog` 헥사고날의 `EventCallLoggingAspect`가 공통 이벤트 발행기와 Spring `@EventListener`의 송수신 흐름을 기록한다. 개별 이벤트나 리스너에 로깅 전용 어노테이션을 추가하지 않는다.

```text
EVENT >>>>> REQ callId=EVT-00000001, sequence=01, depth=0, sender=ReliableEventPublisher.publishAsync, event=PortfolioDataRequestedEvent, payload=...
EVENT <<<<< RES callId=EVT-00000001, sequence=02, depth=1, receiver=CollectPortfolioDataEventListener.collect, event=PortfolioDataRequestedEvent, payload=...
```

- 송신 로그에는 `>>>>> REQ`, 수신 로그에는 `<<<<< RES`를 사용한다.
- 동일한 동기 이벤트 체인의 송신과 수신은 같은 `callId`로 연결한다.
- `sequence`는 이벤트 발행, 수신, 후속 이벤트 자동 발행 순서에 따라 증가한다.
- 리스너가 이벤트를 반환해 Spring이 자동 재발행하면 `status=AUTO_PUBLISH` 송신 로그를 기록한다.
- 비동기 이벤트는 실제 Future가 완료된 시점에 성공 또는 실패 결과를 기록한다.
- 이벤트 Payload에도 함수 호출 로그와 동일한 민감정보 마스킹 및 크기 제한을 적용한다.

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
[ ] 함수 매개변수가 3개 이상이면 Parameter Object로 묶었거나 명확한 예외 사유가 있는가?
[ ] 객체 변환 시 대상 객체의 Builder를 사용했는가?
[ ] 조건문의 논리 연산자가 3개 이상이면 조건별로 줄바꿈했는가?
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
18. 객체 변환 시 대상 객체가 제공하는 Builder를 사용한다.
18. 직접 선언하는 모든 함수에 JavaDoc을 작성한다.
19. 테스트의 주요 입력과 결과를 안전한 로그로 확인할 수 있게 한다.
20. 이벤트 추적 식별자는 의미 단위 접근 함수를 통해 조회한다.
21. 조건문의 논리 연산자가 3개 이상이면 조건별로 줄바꿈한다.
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

------

# **24. 재시도 규칙**

외부 API 호출과 이벤트 발행처럼 일시적인 장애로 실패할 수 있는 경계에는 `@RetryableOperation`을 사용한다. 호출부에서 반복문과 `Thread.sleep()`을 직접 작성하지 않는다.

## **24.1 기본 정책**

기본 설정은 최초 호출 이후 최대 5번 재시도한다. 최초 2번은 즉시 재시도하고 이후부터 1초를 시작으로 2배씩 대기 시간을 늘린다. 대기 시간은 기본 최대 30초를 초과하지 않는다.

```java
@RetryableOperation
public ExternalResponse call() {
    // 외부 API 호출
}
```

위 설정의 재시도 간격은 다음과 같다.

```text
최초 호출 → 즉시 → 즉시 → 1초 → 2초 → 4초
```

| **속성**               | **기본값**     | **의미**                         |
| ---------------------- | -------------- | ------------------------------- |
| `retryCount`           | `5`            | 최초 호출 이후 최대 재시도 횟수 |
| `immediateRetryCount`  | `2`            | 대기 없이 즉시 재시도할 횟수    |
| `initialDelayMillis`   | `1_000`        | 첫 지연 재시도의 대기 시간       |
| `delayMultiplier`      | `2.0`          | 지수 백오프 배수                 |
| `maxDelayMillis`       | `30_000`       | 재시도 1회당 최대 대기 시간      |
| `retryableStatusCodes` | `{429, 500}`   | 재시도할 HTTP 상태 코드          |
| `retryableExceptions`  | `{}`           | 상태 코드가 없는 재시도 예외 타입 |
| `retryOnAnyException`  | `false`        | 모든 예외의 재시도 여부          |
| `mode`                 | `SYNC`         | 동기 또는 비동기 실행 방식       |

## **24.2 HTTP 상태 코드 규칙**

외부 API는 일시적인 장애로 회복될 가능성이 있는 상태만 재시도한다. 기본적으로 `429`, `500`만 재시도하며 `404`처럼 반복 호출로 결과가 달라지지 않는 상태는 즉시 호출자에게 반환한다. HTTP 응답 자체가 없는 연결 실패와 타임아웃은 `retryableExceptions`에 `RestClientException.class`를 선언한다. HTTP 상태가 확인되면 예외 타입보다 상태 코드 정책을 우선하므로 `404`가 통신 예외의 하위 타입이어도 재시도하지 않는다.

대상 기관의 명세에 따라 재시도 가능한 상태가 다르면 어노테이션에서 명시한다.

```java
@RetryableOperation(retryableStatusCodes = {429, 500, 502, 503, 504})
public ExternalResponse call() {
    // 외부 API 호출
}
```

## **24.3 동기 재시도 규칙**

API 응답이나 현재 업무의 완료 결과를 호출자에게 즉시 반환해야 하는 경우 `SYNC`를 사용한다.

- 동기 재시도는 반드시 유한 횟수로 설정한다.
- 최종 성공 결과 또는 마지막 예외를 현재 호출자에게 반환한다.
- 무제한 재시도는 HTTP 응답을 영구적으로 점유할 수 있으므로 허용하지 않는다.

## **24.4 비동기 재시도 규칙**

호출 응답 시간보다 최종 전달 보장이 중요한 이벤트나 후속 거래는 `ASYNC`를 사용할 수 있다.

```java
@RetryableOperation(
    retryCount = RetryableOperation.DEFAULT_RETRY_COUNT,
    retryableExceptions = RestClientException.class,
    mode = RetryExecutionMode.ASYNC
)
public CompletableFuture<Void> publishAsync(final Object event) {
    // 이벤트 발행
}
```

- 비동기 재시도 함수는 반드시 `CompletableFuture`를 반환한다.
- `publishAsync()`는 최초 호출 이후 최대 5회까지만 재시도한다.
- 무제한 `publishAsyncUnlimited()`는 `ASYNC`에서만 허용한다.
- 비동기 작업은 호출 시점의 이벤트 추적 컨텍스트를 작업 스레드로 전파한다.
- Future의 실제 완료 시점에 성공 또는 실패 이벤트 로그를 기록한다.
- 무제한 재시도는 프로세스 재시작 시 소실될 수 있으므로 영구 전달 보장이 필요한 경우 Outbox 또는 메시지 브로커 도입을 우선 검토한다.

## **24.5 이벤트 발행 규칙**

Spring의 `ApplicationEventPublisher`를 업무 서비스에서 직접 사용하지 않고 `ReliableEventPublisher`를 통해 발행한다.

```java
reliableEventPublisher.publish(event);       // 완료 결과가 필요한 동기 이벤트
reliableEventPublisher.publishAsync(event);  // 최대 5회 재시도하는 비동기 이벤트
reliableEventPublisher.publishAsyncUnlimited(event); // 전달 보장이 우선인 무제한 비동기 이벤트
```

이벤트 발행은 리스너 내부에서 발생한 `429`, `500` 또는 HTTP 응답이 없는 `RestClientException` 계열의 일시적 통신 장애만 재시도한다. 도메인 검증, 설정, 파일 및 데이터 오류까지 무제한 재시도하지 않는다. 동기 이벤트 체인의 리스너가 실패하면 전체 이벤트 체인이 다시 실행될 수 있으므로 이벤트 처리 로직은 멱등성을 보장해야 한다.

리포트 생성처럼 처리 시간이 길고 이벤트 완료 결과를 API 요청 스레드에서 기다릴 필요가 없는 작업은 비동기 발행을 사용한다. 외부 거래 조회 횟수를 제한해야 하는 포트폴리오 리포트는 `publishAsync()`를 사용하고, 기존 일일 거시경제 리포트는 `publishAsyncUnlimited()`를 사용한다. API는 이벤트 완료를 기다리지 않고 요청 ID와 `ACCEPTED` 상태를 HTTP `202 Accepted`로 반환한다. 최종 Markdown과 PDF는 이벤트 리스너가 영구 저장소에 저장한다.

## **24.6 이벤트 로그 순번 규칙**

재시도 대상 함수에 `@EventTracked`가 함께 선언된 경우 `RetryAspect`가 `EventLoggingAspect` 바깥에서 각 호출 시도를 다시 실행한다. 따라서 실패한 재시도와 최종 성공 또는 실패를 모두 별도의 `trz_event_log` 행으로 저장한다. 동일한 원거래 ID와 트랜잭션 ID를 유지하며 `method_sequence_number`를 `01`부터 최대 `99`까지 증가시킨다.

트랜잭션 이벤트 ID의 순번은 업무 이벤트 단계에 사용하고, 동일한 함수의 재시도 횟수에는 메서드 순번을 사용한다.

------

# **25. 인메모리 상태 및 캐시 규칙**

요청이나 이벤트 처리 결과가 계속 추가되는 용도로 크기 제한이 없는 `HashMap` 또는 `ConcurrentHashMap`을 사용하지 않는다.

## **25.1 영구 결과의 존재 확인**

Markdown, PDF, DB 레코드처럼 영구 저장된 결과가 있으면 메모리 `Map`을 존재 여부의 원본으로 사용하지 않는다. 저장소 조회 포트를 통해 실제 결과물의 존재 여부를 확인한다.

```java
final Optional<SavedPdfDocument> existing = markdownToPdfPort.find(markdownFileName);
```

이를 통해 애플리케이션 재시작 후에도 기존 결과를 인식하고, 메모리 상태가 무한히 증가하거나 캐시 만료 후 같은 결과를 다시 생성하는 문제를 방지한다.

## **25.2 임시 이벤트 데이터**

후속 이벤트에 전달하기 위한 중간 스냅샷처럼 영구 보관할 필요가 없는 데이터는 다음 조건을 모두 적용한다.

- 출력 포트를 통해 캐시 구현을 추상화한다.
- 정상 소비 시 조회와 삭제를 하나의 원자적 연산으로 처리한다.
- 후속 이벤트가 실패해 소비되지 않더라도 TTL로 만료한다.
- `maximumSize`를 설정하여 순간적인 요청 증가에도 메모리 상한을 보장한다.

현재 포트폴리오 중간 스냅샷은 최대 1,000건, 10분 TTL을 적용한다.

## **25.3 공통 캐시 제한**

모든 Caffeine 캐시는 데이터 특성에 맞는 `maximumSize`를 반드시 설정한다. 시간에 따라 유효성이 사라지는 데이터에는 `expireAfterWrite` 또는 `expireAfterAccess`도 함께 설정한다.

| **캐시**                  | **최대 크기** | **만료 정책** |
| ------------------------- | ------------- | ------------- |
| 포트폴리오 중간 스냅샷   | 1,000         | 저장 후 10분  |
| 환율 조회 결과            | 1,000         | 저장 후 1분   |
| 증권사 인증 토큰          | 100           | 토큰 자체 만료 검증 |

정적 포맷 설정이나 전략 레지스트리처럼 애플리케이션 시작 시 크기가 확정되고 이후 증가하지 않는 불변 `Map`은 이 제한의 대상이 아니다.

------

# **26. 서비스 스키마와 감사 컬럼 규칙**

업무 이력 테이블은 발행 또는 소유 서비스의 4자리 서비스 코드를 스키마명으로 사용한다.

- 이벤트 로그는 `EVLG` 스키마에서 관리한다.
- 알림 발송 이력은 `NOTI` 스키마에서 관리한다.
- JPA Entity는 `@Table(schema = "서비스코드")`로 소유 스키마를 명시한다.
- SQL의 테이블, 외래키와 인덱스에도 스키마를 명시한다.

상태가 변경되는 업무 이력 테이블에는 다음 감사 컬럼을 필수로 둔다.

| 컬럼 | 타입 | 규칙 |
| --- | --- | --- |
| `created_at` | `TIMESTAMP WITH TIME ZONE` | 최초 INSERT 시각, 이후 변경 금지 |
| `updated_at` | `TIMESTAMP WITH TIME ZONE` | INSERT 및 UPDATE 시 최종 변경 시각 |

공통 JPA 감사 컬럼은 `AuditableEntity`를 상속하여 관리한다. 이벤트 로그처럼 발생·시작·완료
시각을 자체 컬럼으로 기록하고 INSERT 위주로 관리하는 테이블은 상속 대상에서 제외한다.
상태 기반 비동기 업무는
요청 진입 시 준비 상태를 INSERT하고, 완료 또는 실패 시 동일 키의 행을 UPDATE한다.
이메일 발송은 `PREPARING → SUCCESS` 또는 `PREPARING → FAILED` 전이만 사용한다.

------

# **26. 이벤트 JavaDoc 규칙**

모듈 사이에 전달되는 이벤트 클래스에는 이벤트의 업무 목적과 송신·수신 서비스를 클래스 JavaDoc으로 명시한다. 코드를 처음 확인하는 개발자가 발행 지점과 소비 지점을 별도 검색 없이 파악할 수 있어야 한다.

## **26.1 기본 형식**

```java
/**
 * 지정한 증권 계좌의 포트폴리오 데이터 수집을 요청하는 이벤트입니다.
 *
 * <ul>
 *   <li>송신 서비스: {@code Reporting - CreatePortfolioReportService}</li>
 *   <li>수신 서비스: {@code Trading - CollectPortfolioDataEventListener}</li>
 * </ul>
 *
 * @param trace 이벤트 추적 정보
 * @param requestId 포트폴리오 리포트 요청 식별자
 * @param broker 조회할 증권사 정보
 * @param accountSequence 증권사 계좌 순번
 * @param requestedAt 포트폴리오 데이터 수집 요청 시각
 */
public record PortfolioDataRequestedEvent(
    EventTrace trace,
    String requestId,
    BrokerSnapshot broker,
    int accountSequence,
    Instant requestedAt
) implements TraceableEvent {
}
```

- 첫 문장은 이벤트가 발생한 이유와 전달하는 업무 의미를 설명한다.
- 송신 서비스는 `모듈명 - 발행 컴포넌트명`으로 작성한다.
- 수신 서비스는 `모듈명 - 수신 컴포넌트명`으로 작성한다.
- 한 이벤트를 여러 서비스가 수신하면 수신 서비스를 각각 별도 항목으로 작성한다.
- `@EventListener` 함수의 반환값으로 자동 발행되는 이벤트도 해당 리스너를 송신 서비스로 작성한다.
- record의 모든 구성요소는 `@param`으로 업무 의미를 설명한다.

## **26.2 모듈 의존성 규칙**

이벤트 JavaDoc 때문에 다른 모듈에 컴파일 의존성이 추가되어서는 안 된다. 다른 모듈의 송신·수신 컴포넌트는 `{@link}`로 연결하지 않고 `{@code 모듈명 - 컴포넌트명}` 형식의 텍스트로 작성한다.

이벤트 내부에서만 사용하는 Snapshot, Value Object는 독립적으로 발행·수신되지 않으므로 송신·수신 서비스 JavaDoc 대상에서 제외한다. 해당 객체가 별도 이벤트로 승격되면 동일한 규칙을 적용한다.
