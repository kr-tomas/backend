# 데이터베이스 테이블 명세

`src/main/resources/db/migration/`의 Flyway 마이그레이션을 기준으로 TOMAS가 직접 관리하는 테이블을 설명한다. `ObjectId`와 업무 식별자는 하이픈 포함 36자 `VARCHAR(36)`으로 저장하고, 이벤트 로그의 span UUID만 하이픈 없는 32자 `VARCHAR(32)`로 저장한다.

테이블 관계는 [데이터베이스 ERD](database_erd.md)를 참고한다.

## 스키마 관계

- `EVLG`: 이벤트와 메서드 실행 로그
- `NOTI`: 알림 채널 발송 이력(현재 이메일)
- `ACCT`: 실제 증권사 계좌, 가상 계좌, 보유 주식, 거래 내역
- `TRAD`: 주문 요청과 처리 결과 이력
- `CUST`: 고객, 등록 증권사, LLM 설정, 자동매매 설정, 정기 작업 구독
- `AGNT`: AI 에이전트 대화 세션과 메시지

## `EVLG.org_event_log`

원거래 이벤트의 최초 진입 정보를 저장한다.

| 컬럼              | 타입       | 필수 | 설명                           |
|-------------------|------------|-----:|--------------------------------|
| `org_event_id`    | `VARCHAR(36)` |    Y | 원거래 ObjectId                |
| `tr_dt`           | `VARCHAR(8)`  |    Y | 거래 일자 `yyyyMMdd`           |
| `tr_tm`           | `VARCHAR(8)`  |    Y | 거래 시각                      |
| `service_code`    | `VARCHAR(4)`  |    Y | 최초 요청을 소유한 서비스 코드 |
| `sequence_number` | `VARCHAR(2)`  |    Y | 원거래 순번. 항상 `00`         |

- PK: `org_event_id`, `tr_dt`, `tr_tm`

## `EVLG.trz_event_log`

원거래에서 발생한 후속 이벤트를 저장한다.

| 컬럼                                     | 타입                       | 필수 | 설명                        |
|------------------------------------------|----------------------------|-----:|-----------------------------|
| `org_event_id`, `org_tr_dt`, `org_tr_tm` | `VARCHAR(36)`, `VARCHAR(8)` |    Y | 원거래 식별자와 일시        |
| `trz_event_id`, `trz_tr_dt`, `trz_tr_tm` | `VARCHAR(36)`, `VARCHAR(8)` |    Y | 후속 거래 식별자와 일시     |
| `trz_service_code`                       | `VARCHAR(4)`                |    Y | 후속 이벤트 발행 서비스     |
| `sequence_number`                        | `VARCHAR(2)`                |    Y | 후속 이벤트 순번. `00` 불가 |
| `handler_service_code`                   | `VARCHAR(4)`                |    Y | 이벤트 처리 서비스          |
| `event_name`                             | `VARCHAR(150)`              |    Y | 이벤트 클래스명             |
| `started_at`                             | `TIMESTAMP WITH TIME ZONE` |    Y | 처리 시작 시각              |

## `EVLG.trz_method_log`

후속 이벤트 처리 중 실행된 메서드와 소요 시간을 저장한다.

| 컬럼                                                        | 타입                       |   필수 | 설명                       |
|-------------------------------------------------------------|----------------------------|-------:|----------------------------|
| `trz_event_id`, `trz_tr_dt`, `trz_tr_tm`, `sequence_number` | `VARCHAR(36)`, `VARCHAR(8)`, `VARCHAR(2)` | Y | 후속 거래 식별자 |
| `method_sequence_number`                                    | `VARCHAR(2)`              | Y | 메서드 실행 순번 `01`~`99` |
| `service_code`                                              | `VARCHAR(4)`              | Y | 실행 서비스 코드           |
| `method_signature`                                          | `VARCHAR(500)`             |      Y | 실행 메서드 시그니처       |
| `span_id`, `parent_span_id`                                 | `VARCHAR(32)`             | 조건부 | 하이픈 없는 UUID 호출 추적 식별자 |
| `retry_attempt`                                             | `INTEGER`                  |      Y | 재시도 횟수                |
| `execution_status`                                          | `VARCHAR(10)`              |      Y | `SUCCESS`, `FAILED`        |
| `started_at`, `completed_at`                                | `TIMESTAMP WITH TIME ZONE` |      Y | 시작·완료 시각             |
| `elapsed_ms`                                                | `BIGINT`                   |      Y | 실행 시간(ms)              |

## `EVLG.error_trz_log`

실패한 메서드 실행의 예외 상세를 저장한다.

| 컬럼                  | 타입            | 필수 | 설명                |
|-----------------------|-----------------|-----:|---------------------|
| 거래·메서드 식별 컬럼 | `VARCHAR`       |    Y | `trz_method_log` FK |
| `error_code`          | `VARCHAR(9)`     |    Y | 프로젝트 오류 코드  |
| `exception_type`      | `VARCHAR(255)`  |    Y | 예외 클래스명       |
| `error_message`       | `TEXT`          |    N | 암호화된 예외 메시지 |
| `stack_trace`         | `TEXT`          |    Y | 암호화된 스택 트레이스 |

## `NOTI.email_delivery_history`

이메일 발송 준비와 최종 결과를 저장한다.

| 컬럼                             | 타입                       | 필수 | 설명                             | 암호화여부 |
|----------------------------------|----------------------------|-----:|----------------------------------|-----------:|
| `org_event_id`, `tr_dt`, `tr_tm` | `VARCHAR(36)`, `VARCHAR(8)` | Y | 원거래 식별자와 일시             |          N |
| `delivery_status`                | `VARCHAR(10)`              |    Y | `PREPARING`, `SUCCESS`, `FAILED` |          N |
| `error_code`                     | `VARCHAR(9)`                  |    N | 발송 실패 코드                   |          N |
| `masked_local_part`              | `VARCHAR(512)`             |    Y | 마스킹한 이메일 local-part       |          Y |
| `email_domain`                   | `VARCHAR(512)`             |    Y | 이메일 도메인                    |          Y |
| `completed_at`                   | `TIMESTAMP WITH TIME ZONE` |    N | 발송 완료 시각                   |          N |
| `created_at`, `updated_at`       | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각                   |          N |

## `ACCT.account`

증권사에 실제 등록된 계좌를 저장한다.

| 컬럼                       | 타입                       | 필수 | 설명                                           | 암호화여부 |
|----------------------------|----------------------------|-----:|------------------------------------------------|-----------:|
| `account_id`               | `VARCHAR(36)`                 |    Y | 시스템 계좌 ObjectId                               |          N |
| `customer_id`              | `VARCHAR(36)`              |    Y | 소유 고객 ObjectId                              |          N |
| `broker`                   | `VARCHAR(20)`              |    Y | 증권사 코드                                    |          N |
| `account_number`           | `VARCHAR(512)`             |    Y | 실제 증권사 계좌번호                           |          Y |
| `account_name`             | `VARCHAR(100)`             |    Y | 계좌 표시명                                    |          N |
| `registered_amount`        | `NUMERIC(20,4)`            |    Y | 시스템에 등록한 금액. 실제 잔액과 다를 수 있음 |          N |
| `currency`                 | `VARCHAR(3)`               |    Y | ISO 통화 코드                                  |          N |
| `created_at`, `updated_at` | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각                                 |          N |

- `customer_id`, `broker`, `account_number` 조합으로 유일하다.
- `customer_id` 인덱스로 고객별 실제 계좌를 조회한다. 모듈 결합을 피하기 위해 DB FK는 두지 않는다.

## `ACCT.virtual_account`

실제 증권사 계좌를 논리적으로 분리한 가상 계좌를 저장한다.

| 컬럼                       | 타입                       | 필수 | 설명                                           | 암호화여부 |
|----------------------------|----------------------------|-----:|------------------------------------------------|-----------:|
| `account_id`               | `VARCHAR(36)`                 |    Y | 시스템 계좌 ObjectId                               |          N |
| `brokerage_account_id`     | `VARCHAR(36)`                 |    Y | 상위 `ACCT.account` FK                         |          N |
| `account_number`           | `VARCHAR(20)`              |    Y | 가상 계좌 자체 계좌번호. 최대 20자            |          N |
| `account_name`             | `VARCHAR(100)`             |    Y | 가상 계좌명                                    |          N |
| `registered_amount`        | `NUMERIC(20,4)`            |    Y | 시스템에 등록한 금액. 실제 잔액과 다를 수 있음 |          N |
| `currency`                 | `VARCHAR(3)`               |    Y | ISO 통화 코드                                  |          N |
| `created_at`, `updated_at` | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각                                 |          N |

- `brokerage_account_id`는 반드시 `ACCT.account`(실제 계좌)를 참조한다. 가상 계좌를 상위 계좌로 사용할 수 없다.
- 같은 상위 계좌 안에서 `account_name`은 유일하다.

## `ACCT.toss_brokerage_account`

토스증권 실제 계좌에만 필요한 계좌 일련번호를 저장한다. 다른 증권사의 전용 필드는 실제 요구사항을 확인한 뒤 별도 상세 테이블로 추가한다.

| 컬럼               | 타입       | 필수 | 설명                                                |
|--------------------|------------|-----:|-----------------------------------------------------|
| `account_id`       | `VARCHAR(36)` |    Y | `ACCT.account`의 토스증권 실제 계좌 ID              |
| `account_sequence` | `INTEGER`  |    Y | 토스증권 API의 `accountSeq`. 1 이상의 계좌 일련번호 |

- PK/FK: `account_id`
- `account_sequence`는 고객별 인증정보에서 조회한 값이므로 고객 간 중복될 수 있다.

## `ACCT.account_holding`

실제 또는 가상 계좌 단위의 현재 보유 주식을 저장한다.

| 컬럼                       | 타입                       | 필수 | 설명                       |
|----------------------------|----------------------------|-----:|----------------------------|
| `account_id`               | `VARCHAR(36)`                 |    Y | 보유 주식을 소유한 실제 또는 가상 계좌 ID. `ACCT.account`/`ACCT.virtual_account` 중 하나를 참조하므로 FK는 없다 |
| `market`                   | `VARCHAR(10)`              |    Y | `Market` enum 값           |
| `symbol`                   | `VARCHAR(6)`               |    Y | 종목 심볼. 최대 6자        |
| `quantity`                 | `NUMERIC(20,4)`            |    Y | 보유 수량                  |
| `average_price`            | `NUMERIC(20,4)`            |    Y | 평균 매수가                |
| `currency`                 | `VARCHAR(3)`               |    Y | 가격 통화                  |
| `created_at`, `updated_at` | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각             |

- PK는 계좌·마켓·심볼 조합이다.
- 마켓 값: `KOSPI`, `KOSDAQ`, `NYSE`, `NASDAQ`, `AMEX`, `KR_ETC`, `US_ETC`.

## `ACCT.account_transaction`

실제 또는 가상 계좌에서 발생한 거래를 저장한다. 거래를 발생시킨 계좌 자신의 계좌번호(실제 계좌 거래는 실제 계좌번호, 가상 계좌 거래는 가상 계좌번호)를 `account_number`에 함께 저장한다.

| 컬럼                       | 타입                       | 필수 | 설명                                                          | 암호화여부 |
|----------------------------|----------------------------|-----:|-----------------------------------------------------------------|-----------:|
| `transaction_id`           | `VARCHAR(36)`                 |    Y | 거래 ObjectId                                                        |          N |
| `account_id`               | `VARCHAR(36)`                 |    Y | 거래를 귀속할 실제 또는 가상 계좌 ID. `ACCT.account`/`ACCT.virtual_account` 중 하나를 참조하므로 FK는 없다 |          N |
| `account_number`           | `VARCHAR(512)`             |    Y | 거래를 발생시킨 계좌 자신의 계좌번호                             |          Y |
| `broker_transaction_id`    | `VARCHAR(512)`             |    N | 암호화된 증권사 거래 식별자          |          Y |
| `transaction_type`         | `VARCHAR(30)`              |    Y | 거래 종류. 입출금·매수·매도 등       |          N |
| `market`                   | `VARCHAR(10)`              |    N | 주식 거래의 `Market` enum 값         |          N |
| `symbol`                   | `VARCHAR(6)`               |    N | 주식 거래 종목 심볼                  |          N |
| `quantity`                 | `NUMERIC(20,4)`            |    N | 거래 수량                            |          N |
| `unit_price`               | `NUMERIC(20,4)`            |    N | 단가                                 |          N |
| `amount`                   | `NUMERIC(20,4)`            |    Y | 총 거래 금액                         |          N |
| `currency`                 | `VARCHAR(3)`               |    Y | 거래 통화                            |          N |
| `transacted_at`            | `TIMESTAMP WITH TIME ZONE` |    Y | 거래 발생 시각                       |          N |
| `created_at`, `updated_at` | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각                       |          N |

## `TRAD.order_history`

증권사 주문 요청과 처리 결과를 저장한다. 주문 결과가 불확실한 경우에도 동일 `client_order_id`로 재주문하지 않고 이 테이블과 주문 조회 API를 통해 상태를 확인한다.

| 컬럼                       | 타입                       | 필수 | 설명                                                   | 암호화여부 |
|----------------------------|----------------------------|-----:|--------------------------------------------------------|-----------:|
| `client_order_id`          | `VARCHAR(36)`              |    Y | 서버가 생성한 주문 멱등키이자 PK                       |          N |
| `org_event_id`             | `VARCHAR(32)`                 |    Y | 주문을 시작한 원거래 UUID                              |          N |
| `tr_dt`, `tr_tm`           | `VARCHAR(8)`                  |    Y | 주문 요청 일자와 시각                                  |          N |
| `broker`                   | `VARCHAR(20)`              |    Y | 주문을 전달한 증권사 코드                              |          N |
| `account_number`           | `VARCHAR(512)`             |    Y | 증권사에 등록된 실제 계좌번호                          |          Y |
| `market`                   | `VARCHAR(10)`              |    Y | `StockMarket` enum 값                                  |          N |
| `symbol`                   | `VARCHAR(6)`               |    Y | `Symbol` 값 객체. 종목 심볼                            |          N |
| `side`                     | `VARCHAR(10)`              |    Y | `OrderSide`: `BUY` 매수, `SELL` 매도                   |          N |
| `order_type`               | `VARCHAR(10)`              |    Y | `OrderType`: `LIMIT` 지정가, `MARKET` 시장가           |          N |
| `quantity`                 | `NUMERIC(20,4)`            |    Y | 주문 수량                                              |          N |
| `price`                    | `NUMERIC(20,4)`            |    N | 주문 가격. 시장가 주문은 `NULL` 가능                   |          N |
| `currency`                 | `VARCHAR(3)`               |    Y | 주문 통화                                              |          N |
| `status`                   | `VARCHAR(10)`              |    Y | 요청 처리 상태: `READY`, `SUCCESS`, `FAILED`, `CANCEL` |          N |
| `broker_order_id`          | `VARCHAR(100)`             |    N | 현재 유효한 토스증권 주문 ID.                          |          N |
| `error_code`               | `VARCHAR(9)`                  |    N | 주문 실패 코드                                         |          N |
| `completed_at`             | `TIMESTAMP WITH TIME ZONE` |    N | 주문 요청 처리 완료 시각                               |          N |
| `created_at`, `updated_at` | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각                                         |          N |

`side`는 체결 상태가 아니라 매수/매도 방향이며 `OrderSide` enum으로 관리한다.

## `TRAD.order_amendment_history`

`TRAD.order_history`와 기본키를 공유하는 1:1 주문 정정 이력이다. 정정 전후 ID와 처리 상태는 이 테이블에 분리한다.

| 컬럼                       | 타입                       | 필수 | 설명                                        |
|----------------------------|----------------------------|-----:|---------------------------------------------|
| `client_order_id`          | `VARCHAR(36)`              |    Y | 주문 이력 PK이자 FK. 주문과 정정의 1:1 관계 |
| `org_event_id`             | `VARCHAR(36)`              |    Y | 최근 정정을 시작한 원거래 ObjectId          |
| `tr_dt`, `tr_tm`           | `VARCHAR(8)`                  |    Y | 최근 정정 요청 일자와 시각                  |
| `account_sequence`         | `INTEGER`                  |    Y | 토스증권 계좌 순번                          |
| `original_broker_order_id` | `VARCHAR(100)`             |    Y | 정정 대상 토스증권 주문 ID                  |
| `amended_broker_order_id`  | `VARCHAR(100)`             |    N | 정정 성공 시 토스증권이 새로 발급한 주문 ID |
| `order_type`               | `VARCHAR(10)`              |    Y | 정정 주문 유형                              |
| `quantity`                 | `NUMERIC(20,4)`            |    N | 정정 수량                                   |
| `price`                    | `NUMERIC(20,4)`            |    N | 정정 가격                                   |
| `status`                   | `VARCHAR(10)`              |    Y | 처리 상태: `READY`, `SUCCESS`, `FAILED`     |
| `error_code`               | `VARCHAR(9)`                  |    N | 정정 실패 코드                              |
| `completed_at`             | `TIMESTAMP WITH TIME ZONE` |    N | 정정 처리 완료 시각                         |
| `created_at`, `updated_at` | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각                              |

## `TRAD.order_cancellation_history`

`TRAD.order_history`와 기본키를 공유하는 1:1 주문 취소 이력이다. 취소 요청의 원주문 ID, 토스증권 취소 주문 ID와 처리 상태를 저장한다.

| 컬럼                        | 타입                       | 필수 | 설명                                        |
|-----------------------------|----------------------------|-----:|---------------------------------------------|
| `client_order_id`           | `VARCHAR(36)`              |    Y | 주문 이력 PK이자 FK. 주문과 취소의 1:1 관계 |
| `org_event_id`              | `VARCHAR(36)`              |    Y | 최근 취소를 시작한 원거래 ObjectId          |
| `tr_dt`, `tr_tm`            | `VARCHAR(8)`                  |    Y | 최근 취소 요청 일자와 시각                  |
| `account_sequence`          | `INTEGER`                  |    Y | 토스증권 계좌 순번                          |
| `original_broker_order_id`  | `VARCHAR(100)`             |    Y | 취소 대상 토스증권 주문 ID                  |
| `cancelled_broker_order_id` | `VARCHAR(100)`             |    N | 취소 성공 시 토스증권이 발급한 주문 ID      |
| `quantity`                  | `NUMERIC(20,4)`            |    N | 취소 수량. `NULL`이면 미체결 수량 전체      |
| `status`                    | `VARCHAR(10)`              |    Y | 처리 상태: `READY`, `SUCCESS`, `FAILED`     |
| `error_code`                | `VARCHAR(9)`                  |    N | 취소 실패 코드                              |
| `completed_at`              | `TIMESTAMP WITH TIME ZONE` |    N | 취소 처리 완료 시각                         |
| `created_at`, `updated_at`  | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각                              |

## `CUST.customer`

정기 작업 결과를 수신하는 고객을 저장한다.

| 컬럼                       | 타입                       | 필수 | 설명                            | 암호화여부 |
|----------------------------|----------------------------|-----:|---------------------------------|-----------:|
| `customer_id`              | `VARCHAR(36)`                 |    Y | 고객 ObjectId                       |          N |
| `nickname`                 | `VARCHAR(50)`               |    Y | Shell 환영 화면에 표시할 닉네임 |          N |
| `email_address`            | `VARCHAR(1024)`             |    Y | 리포트 수신 이메일. 고객별 유일 |          Y |
| `created_at`, `updated_at` | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각                  |          N |

## `CUST.customer_broker`

고객이 등록한 증권사와 Open API 인증 정보를 저장한다.

| 컬럼                       | 타입                       | 필수 | 설명                         |
|----------------------------|----------------------------|-----:|------------------------------|
| `customer_id`              | `VARCHAR(36)`                 |    Y | 고객 FK, PK                  |
| `broker`                   | `VARCHAR(20)`              |    Y | 증권사 코드, PK              |
| `client_id`                | `VARCHAR(512)`             |    Y | 암호화된 Open API Client ID  |
| `client_secret`            | `VARCHAR(1024)`            |    Y | 암호화된 Open API Client Secret |
| `created_at`, `updated_at` | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각               |

- PK: `customer_id`, `broker`
- 고객은 증권사별 인증 정보를 하나만 등록하며 재등록 시 같은 행을 유지하고 인증 정보를 교체한다.

## `CUST.customer_llm`

고객이 Shell에서 등록한 LLM API 키와 모델을 저장한다.

| 컬럼                       | 타입                       | 필수 | 설명                                  |
|----------------------------|----------------------------|-----:|---------------------------------------|
| `customer_llm_id`          | `UUID`                     |    Y | LLM 설정 PK                           |
| `customer_id`              | `VARCHAR(36)`              |    Y | 고객 FK                               |
| `provider`                 | `VARCHAR(20)`              |    Y | `CHATGPT`, `CLAUDE`, `GEMINI`         |
| `api_key`                  | `VARCHAR(1024)`            |    Y | 암호화된 LLM API 키                   |
| `model`                    | `VARCHAR(100)`             |    Y | API 호출에 사용할 모델                |
| `created_at`, `updated_at` | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각                        |

- 고객과 프로바이더 조합은 유일하며 재등록 시 API 키와 모델을 교체한다.

## `CUST.customer_auto_trading`

고객이 자동매매 판단에 사용할 LLM을 저장한다.

| 컬럼                       | 타입                       | 필수 | 설명                                  |
|----------------------------|----------------------------|-----:|---------------------------------------|
| `customer_id`              | `VARCHAR(36)`              |    Y | 고객 FK이자 PK                        |
| `llm_provider`             | `VARCHAR(20)`              |    Y | `CHATGPT`, `CLAUDE`, `GEMINI`         |
| `created_at`, `updated_at` | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각                        |

## `CUST.customer_scheduled_job`

고객별 정기 작업 사용 여부를 저장한다. 비트마스크 대신 작업별 행을 사용해 작업 추가와 조회를 단순화한다.

| 컬럼                        | 타입                       | 필수 | 설명                                   |
|-----------------------------|----------------------------|-----:|----------------------------------------|
| `customer_id`               | `VARCHAR(36)`                 |    Y | 고객 FK, PK                            |
| `job_type`                  | `VARCHAR(50)`              |    Y | 정기 작업. 현재 `MACROECONOMIC_REPORT`, PK |
| `enabled`                   | `BOOLEAN`                  |    Y | 정기 작업 신청 여부                    |
| `created_at`, `updated_at`  | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각                         |

- PK: `customer_id`, `job_type`

## `AGNT.agent_session`

AI 에이전트 대화 세션을 저장한다.

| 컬럼                       | 타입                       | 필수 | 설명            |
|----------------------------|----------------------------|-----:|-----------------|
| `session_id`               | `VARCHAR(36)`                 |    Y | 세션 ObjectId   |
| `created_at`, `updated_at` | `TIMESTAMP WITH TIME ZONE` |    Y | 생성·수정 시각  |

## `AGNT.agent_message`

세션에 속한 대화 메시지를 저장한다.

| 컬럼         | 타입                       | 필수 | 설명                          |
|--------------|----------------------------|-----:|-------------------------------|
| `message_id` | `VARCHAR(36)`              |    Y | 메시지 ObjectId, PK           |
| `session_id` | `VARCHAR(36)`              |    Y | 세션 FK                       |
| `role`       | `VARCHAR(16)`              |    Y | `USER`, `ASSISTANT`           |
| `content`    | `TEXT`                     |    Y | 메시지 본문                   |
| `provider`   | `VARCHAR(16)`              |    N | 응답한 LLM: `CHATGPT`, `CLAUDE`, `GEMINI` |
| `created_at` | `TIMESTAMP WITH TIME ZONE` |    Y | 생성 시각                     |

- 대화 이력 조회는 `session_id`, `created_at` 순으로 정렬한다.

## 변경 규칙

- 테이블 변경은 신규 Flyway 마이그레이션, JPA Entity, 이 문서를 함께 수정한다.
- enum 값 변경 시 Java enum과 데이터베이스 `CHECK` 제약을 함께 수정한다.
- 전체 계좌번호는 로그에 남기지 않는다. 이력 테이블 저장은 업무상 추적이 필요한 경우로 제한한다.
