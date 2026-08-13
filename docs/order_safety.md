# 토스증권 주문 실행 안전장치

주문 API는 실거래이고 Sandbox 환경이 없다. 실제 주문을 호출하는 코드(#14, #15, #16)를 작성하기 전에, 조회 API와 다른 안전장치를 먼저 구축한다(#25).

## 실행 차단 스위치

- `broker.order.enabled`(환경변수 `BROKER_ORDER_ENABLED`, 기본값 `false`)가 `false`면 `OrderExecutionGuard.ensureEnabled()`가 진입 시점에 `ORDER_EXECUTION_DISABLED`를 던져 즉시 차단한다.
- 증권사가 늘어나도 환경변수가 함께 늘어나지 않도록 `BrokerProperties`의 증권사 공통 설정을 그대로 재사용한다(증권사별 `toss.order.enabled` 같은 개별 스위치를 두지 않는다).
- `local`, `dev` 프로필은 `false`로 고정되어 있다.

## clientOrderId 멱등성

- 호출 측(주문 기능)이 `ClientOrderId`를 생성해 전달한다. 공백 금지, 최대 64자, `[A-Za-z0-9_-]+` 형식만 허용하며 위반 시 `CLIENT_ORDER_ID_INVALID`.
- 중복 방지는 `TRAD.order_history.client_order_id`를 단일 기본키로 두고, 저장 시 DB 유니크 제약 위반(`DataIntegrityViolationException`)을 `DUPLICATE_ORDER_REQUEST`로 변환하는 방식으로 구현한다.
- 별도의 분산 락이나 메모리 캐시가 필요 없다 — DB 트랜잭션 수준에서 원자성이 보장되므로 애플리케이션 재시작 이후에도, 동시 요청 사이에서도 동일하게 동작한다.

## 주문 전용 재시도 정책

주문 API는 프로젝트에서 `@RetryableOperation`을 사용하지 않는 유일한 지점이다. `TossOrderApiExecutor`가 재시도 없이 다음 기준으로 분기한다.

| 상황 | 처리 | 이유 |
|---|---|---|
| 타임아웃/연결 실패 (`ResourceAccessException`) | `ORDER_RESULT_UNCERTAIN` | 응답을 받지 못했을 뿐 증권사에는 이미 접수됐을 수 있다. 재시도하면 이중 접수 위험이 있다. |
| 5xx 응답 | `ORDER_RESULT_UNCERTAIN` | 서버가 주문을 처리한 뒤 응답 직전에 실패했을 가능성을 배제할 수 없다. |
| 4xx 응답 | 기존 `TossErrorTranslator`로 위임 (예: `DUPLICATE_ORDER_REQUEST`, `ORDER_CONFIRM_HIGH_VALUE_REQUIRED`, `ORDER_MAX_AMOUNT_EXCEEDED`, `ORDER_OUTSIDE_REGULAR_HOURS`) | 증권사가 요청을 명확히 거부한 것이므로 재시도 대상이 아니다. |
| 그 외 호출 실패 (직렬화 등) | 기존 `TossErrorTranslator`로 위임 | 응답 여부와 무관한 클라이언트 측 오류. |

`ORDER_RESULT_UNCERTAIN`이 발생한 주문은 주문 조회 API로 실제 상태를 확인하는 별도 절차(#17)를 거쳐야 하며, 이 이슈에서는 처리 흐름을 정의하지 않는다. 주문 전용 RestTemplate(`ORDER_REST_TEMPLATE`, 읽기 타임아웃 15초)을 사용한다.

## 주문 이력 테이블

`TRAD.order_history`에 주문 요청과 결과를 저장한다.

- 기본키는 `client_order_id`(멱등키)이며, 계좌번호와 인증 토큰은 저장하지 않는다 — `account_sequence`(계좌 순번)만 저장해 Toss API 호출 자체가 계좌번호를 요구하지 않는 기존 설계와 일관성을 유지한다.
- `market`, `side`, `order_type`은 `VARCHAR`로 저장한다. 이 시점에는 #14의 주문 도메인 enum(`OrderSide`, `OrderType`, `OrderMarket`)이 존재하지 않으므로, 저장 포트가 특정 도메인 타입에 의존하지 않도록 방향을 유지한다. 호출 측이 `.name()`으로 변환해 전달한다.
- 처리 상태는 `status`(`OrderRequestStatus`: `READY` → `SUCCESS`/`FAILED`)로 관리하며, `EmailDeliveryStatus`/`EmailDeliveryHistoryEntity`의 준비→결과 갱신 패턴을 따른다. 이름을 `OrderStatus`로 짓지 않은 이유는 #14가 별도로 만들 체결/부분체결/취소 등 비즈니스 주문 상태와 겹치지 않기 위함이다.
- `OrderHistoryPort`는 `prepare()`(신규 저장, 중복 시 예외)와 `complete()`(기존 행 갱신, 없으면 `ORDER_NOT_FOUND`)로 분리한다. 이메일 이력의 단일 `save()` upsert와 달리, 주문은 "동일 식별자 재요청은 거부되어야 함"이 핵심 요구사항이라 준비 단계에서 신규 삽입만 시도해야 하기 때문이다.

## 이 이슈의 범위

- 실제 주문 호출 흐름과 도메인 커맨드는 #14가 만든다. #25는 #14가 조립해 쓸 부품(실행 차단 가드, `ClientOrderId` 값 객체, `TossOrderApiExecutor`, `OrderHistoryPort`/Entity/Adapter)만 준비한다.
- 최초 검증용 진입점(`@NonProductionProfile` Controller)은 #14 구현 시점에 적용될 정책이며 이 이슈에 포함하지 않는다.
