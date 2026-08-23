# TOMAS 이벤트 처리 구조

## 1. 문서 목적

이 문서는 TOMAS 프로젝트의 이벤트 발행, 추적 ID 전파, 비동기 처리, 재시도, 실행 로그 저장 및 임시 데이터 수명주기를 설명한다.

현재 이벤트 시스템은 Spring의 인프로세스 `ApplicationEventPublisher`를 기반으로 하며, 공통 AOP를 통해 이벤트 추적과 실행 로그를 관리한다.

---

## 2. 전체 구성

```mermaid
flowchart LR
    API["REST API"]
    UseCase["UseCase / Service"]
    TraceAOP["EventTraceAspect"]
    RetryAOP["RetryAspect"]
    Publisher["ReliableEventPublisher"]
    SpringEvent["ApplicationEventPublisher"]
    Listener["EventListener"]
    External["외부 API"]
    ResultStore["Markdown / PDF 저장소"]
    EventLog["EventLoggingAspect"]
    Database["EVLG 이벤트 로그"]

    API --> UseCase
    TraceAOP --> UseCase
    UseCase --> Publisher
    RetryAOP --> Publisher
    Publisher --> SpringEvent
    SpringEvent --> Listener
    Listener --> External
    Listener --> ResultStore
    EventLog --> Database
```

주요 구성 요소는 다음과 같다.

| 구성 요소 | 책임 |
| --- | --- |
| `@EventTracked` | 추적 대상 함수와 서비스 코드 및 전파 방식을 선언 |
| `EventTraceAspect` | 원거래 ID 생성, 추적 ID 전파 및 `ThreadLocal` 컨텍스트 관리 |
| `EventTraceContext` | 현재 실행 스레드의 `EventTrace` 스택 관리 |
| `ReliableEventPublisher` | 동기 또는 비동기 방식으로 이벤트를 안정적으로 발행 |
| `@RetryableOperation` | 재시도 횟수, 백오프, 최대 지연 및 실행 방식 선언 |
| `RetryAspect` | 동기·비동기 재시도 및 비동기 추적 컨텍스트 전파 |
| `EventLoggingAspect` | 성공·실패 실행 정보를 이벤트 로그 저장 UseCase로 전달 |
| `RecordEventExecutionService` | 이벤트 실행 로그를 별도 트랜잭션에서 비동기로 저장 |

---

## 3. 이벤트 ID 구조

이벤트 ID는 다음 형식으로 생성한다.

```text
yyyyMMddHHmmssSS + SERVICE_CODE + UUID(32자리) + SEQUENCE(2자리)
```

예시는 다음과 같다.

```text
2026081120304512REPT550e8400e29b41d4a71644665544000000
```

| 영역 | 길이 | 예시 | 의미 |
| --- | ---: | --- | --- |
| 시간열 | 16 | `2026081120304512` | `yyyyMMddHHmmssSS` 형식의 생성 시각 |
| 서비스 코드 | 4 | `REPT` | 최초 이벤트 발행 서비스 |
| 랜덤 ID | 32 | `550e...0000` | 하이픈을 제거한 UUID |
| 순번 | 2 | `00` | 이벤트 추적 순번 |

### 3.1 원거래 ID와 트랜잭션 ID

- `orgEventId`는 항상 `00`으로 끝난다.
- 최초 `trzEventId`는 `01`로 시작한다.
- 다음 업무 이벤트 단계로 이동할 때 `02`, `03` 순서로 증가한다.
- 이벤트 추적 순번의 최대값은 `99`이다.
- `orgEventId`와 `trzEventId`는 마지막 두 자리를 제외한 값이 동일해야 한다.

```mermaid
flowchart LR
    ORG["orgEventId · 00"] --> TRZ1["trzEventId · 01"]
    TRZ1 --> TRZ2["trzEventId · 02"]
    TRZ2 --> TRZ3["trzEventId · 03"]
```

### 3.2 서비스 코드

| Enum | 코드 | 용도 |
| --- | --- | --- |
| `TRADING` | `TRAD` | 증권 계좌와 자산 조회 |
| `REPORTING` | `REPT` | 리포트 생성 |
| `ANALYSIS` | `ANLY` | 거시경제 분석 |
| `EXCHANGE` | `EXCH` | 환율 조회 |
| `NOTIFICATION` | `NOTI` | 알림 발송 |
| `ACCOUNT` | `ACCT` | 계좌 관리 |
| `AGENT` | `AGNT` | AI 에이전트 |
| `CUSTOMER` | `CUST` | 고객 설정 |
| `EVENT_PUBLISHER` | `EVPB` | 공통 이벤트 발행 |
| `EVENT_LOG` | `EVLG` | 이벤트 로그 처리 |

---

## 4. 이벤트 추적 전파

`@EventTracked`의 `propagation` 값으로 추적 정보 생성 및 전달 방식을 결정한다.

| 전파 방식 | 동작 |
| --- | --- |
| `ORIGINAL` | 새로운 `orgEventId(00)`와 최초 `trzEventId(01)` 생성 |
| `NEXT` | 메서드 인자의 `TraceableEvent`에서 추적 정보를 읽고 트랜잭션 순번 증가 |
| `CURRENT` | 메서드 인자의 추적 정보를 순번 증가 없이 그대로 사용 |
| `REQUIRED` | 현재 스레드 컨텍스트를 사용하고, 없으면 새로운 추적 정보 생성 |

모든 In Adapter(`adapter.in`)의 진입 함수는 `@EventTracked`를 선언해 이벤트 로그를 남긴다. Controller와 Scheduler는 요청이 시작되는 지점이므로 `ORIGINAL`, 이벤트 리스너는 전달받은 추적 정보를 잇는 `NEXT` 또는 `CURRENT`를 사용한다. Application Service는 In Adapter가 만든 추적 정보를 그대로 이어받도록 `REQUIRED`를 사용한다.

예시는 다음과 같다.

```java
@EventTracked(
    serviceCode = EventServiceCode.REPORTING,
    propagation = EventTracePropagation.ORIGINAL
)
public MacroeconomicReportRequestResult createMacroeconomicReport() {
    // 새로운 이벤트 체인 시작
}
```

이벤트와 Command가 추적 정보를 포함하면 `TraceableEvent`를 구현한다. 호출부에서는 내부 객체를 연속 탐색하지 않고 의미 단위 접근 함수를 사용한다.

```java
event.traceOrgEventIdValue();
event.traceTrzEventIdValue();
event.traceTrzEventSequence();
```

---

## 5. 비동기 이벤트 발행

처리 시간이 긴 리포트 생성은 재시도 한도에 따라 `ReliableEventPublisher.publishAsync()` 또는 `publishAsyncUnlimited()`를 사용한다.

```java
eventPublisher.publishAsync(event);
```

API 요청 스레드는 이벤트 처리가 끝날 때까지 기다리지 않는다. 요청 ID와 `ACCEPTED` 상태를 HTTP `202 Accepted`로 즉시 반환하고, 실제 조회·Markdown 생성·PDF 변환은 재시도 전용 가상 스레드에서 실행한다.

```mermaid
sequenceDiagram
    participant Client as API 호출자
    participant Service as CreateReportService
    participant Publisher as ReliableEventPublisher
    participant Worker as 비동기 가상 스레드
    participant Listener as EventListener 체인

    Client->>Service: POST 리포트 생성
    Service->>Publisher: publishAsync(event)
    Publisher-->>Service: CompletableFuture 즉시 반환
    Service-->>Client: 202 Accepted + requestId
    Publisher->>Worker: 이벤트 발행 작업 제출
    Worker->>Listener: 이벤트 체인 실행
    Listener-->>Worker: Markdown / PDF 생성 완료
```

### 5.1 동기 발행

`ReliableEventPublisher.publish()`는 현재 스레드에서 이벤트 처리 결과가 필요할 때 사용한다. 기본 재시도 횟수만큼 실행한 뒤 최종 성공 결과 또는 예외를 호출자에게 반환한다.

### 5.2 비동기 발행

`ReliableEventPublisher.publishAsync()`는 응답을 기다리지 않되 거래 호출 횟수를 제한해야 하는 작업에 사용하고, `publishAsyncUnlimited()`는 최종 전달이 우선인 작업에 사용한다.

- 반환형은 `CompletableFuture<Void>`이다.
- `publishAsync()`는 이벤트 발행 실패 시 최대 5회 재시도한다.
- `publishAsyncUnlimited()`는 재시도 가능한 장애가 회복될 때까지 재시도한다.
- 호출 시점의 `EventTrace`를 비동기 작업 스레드로 전파한다.
- Future가 실제 완료된 시점에 성공 또는 실패 로그를 기록한다.

---

## 6. 재시도 정책

공통 재시도는 `@RetryableOperation`으로 선언한다.

| 설정 | 기본값 | 의미 |
| --- | ---: | --- |
| `retryCount` | `5` | 최초 호출 이후 최대 재시도 횟수 |
| `immediateRetryCount` | `2` | 대기 없이 바로 재시도할 횟수 |
| `initialDelayMillis` | `1,000` | 첫 지연 재시도의 대기 시간 |
| `delayMultiplier` | `2.0` | 지수 백오프 배수 |
| `maxDelayMillis` | `30,000` | 재시도 1회당 최대 대기 시간 |
| `retryableStatusCodes` | `429, 500` | 기본 HTTP 재시도 상태 |
| `retryableExceptions` | 없음 | HTTP 응답이 없는 통신 장애 등 재시도할 예외 타입 |
| `retryOnAnyException` | `false` | 모든 예외를 재시도할지 여부 |
| `mode` | `SYNC` | 동기 또는 비동기 재시도 방식 |

기본 지연 순서는 다음과 같다.

```text
최초 호출 → 즉시 → 즉시 → 1초 → 2초 → 4초
```

대기 시간은 계속 증가하더라도 `maxDelayMillis`를 초과하지 않는다.

### 6.1 외부 API

외부 API는 `429`, `500`처럼 일시적인 장애로 회복 가능성이 있는 상태만 재시도한다. HTTP 응답을 받지 못한 연결 실패나 타임아웃은 `retryableExceptions`로 선언한다. `404`처럼 반복 호출의 의미가 없는 상태는 예외 타입이 일치하더라도 즉시 실패 처리한다.

토스증권 주문 API는 `@RetryableOperation`을 쓰지 않는 유일한 지점이다. 응답을 받지 못한 주문은 증권사에 이미 접수됐을 가능성이 있어 재시도 대신 결과 불확실(`ORDER_RESULT_UNCERTAIN`)로 올린다. 상세는 `docs/order_safety.md` 참고.

### 6.2 이벤트 발행

이벤트 발행은 리스너 내부의 일시적인 외부 통신 장애만 재시도한다. 설정 오류, 도메인 검증 실패, 파일 오류처럼 반복해도 회복되지 않는 예외는 즉시 중단한다.

```java
@RetryableOperation(
    retryCount = RetryableOperation.DEFAULT_RETRY_COUNT,
    retryableExceptions = RestClientException.class,
    mode = RetryExecutionMode.ASYNC
)
```

`publishAsync()`는 최초 호출 이후 최대 5회까지만 재시도한다. 포트폴리오 리포트처럼 외부 거래 호출 횟수에 제한이 필요한 작업에 사용한다. 최종 전달이 우선인 작업은 `publishAsyncUnlimited()`를 사용하며, 무제한 재시도는 API 응답 스레드를 영구 점유하지 않도록 `ASYNC`에서만 허용한다.

`RetryAspect`가 `EventLoggingAspect`보다 먼저 실행되므로 각 재시도는 이벤트 로깅 AOP를 다시 통과한다. 모든 실패 시도와 최종 성공 또는 실패는 동일한 거래 이벤트 아래 별도의 `EVLG.trz_method_log` 행으로 저장하며, `retry_attempt`는 최초 시도 `0`부터 증가한다.

---

## 7. 이벤트 실행 로그

`EventLoggingAspect`는 `@EventTracked` 함수의 실행 결과를 성공과 실패 모두 저장한다.

```mermaid
erDiagram
    ORG_EVENT_LOG ||--o{ TRZ_EVENT_LOG : contains
    TRZ_EVENT_LOG ||--o{ TRZ_METHOD_LOG : executes
    TRZ_METHOD_LOG ||--o| ERROR_TRZ_LOG : has
```

### 7.1 저장 관계

- `EVLG.org_event_log`: 이벤트 체인의 원거래 정보
- `EVLG.trz_event_log`: 시퀀스별 이벤트 단계와 처리 서비스 정보
- `EVLG.trz_method_log`: 메서드 호출 순서, span, 재시도와 실행 결과
- `EVLG.error_trz_log`: 동일 거래 UUID·일자·시간에서 최초로 발생한 오류 상세

이벤트 로그는 서비스 코드 `EVLG`와 같은 이름의 전용 스키마에서 관리한다.
이벤트 발생·시작·완료 시각을 업무 컬럼으로 이미 보유하므로 공통 감사 컬럼은 사용하지 않는다.

관계는 다음과 같다.

```text
org_event_id 1 ── N trz_event_id
trz_event_id 1 ── N EVLG.trz_method_log
EVLG.trz_method_log 1 ── 0..1 EVLG.error_trz_log
```

### 7.2 이벤트 순번과 메서드 순번

- 이벤트 단계는 `trzEventId`의 마지막 두 자리로 구분한다.
- 동일 거래 이벤트 안의 함수 호출 및 재시도는 호출 진입 시 발급한 `method_sequence_number`로 구분한다.
- `method_sequence_number`는 `01`부터 `99`까지 증가한다.
- 재시도마다 동일한 원거래·트랜잭션 ID를 유지하고 메서드 순번을 증가시킨다.
- `span_id`, `parent_span_id`로 중첩 호출을 복원하고, `retry_attempt`로 최초 호출과 재시도를 구분한다.
- `event_name`은 이벤트 인자가 있으면 실제 이벤트 클래스명을 저장하고, 없으면 진입 메서드명을 저장한다.

### 7.3 오류 상세 중복 방지

오류 상세의 중복 여부는 다음 세 컬럼으로 판단한다.

| 컬럼 | 의미 |
| --- | --- |
| `TRZ_EVENT_ID` | 원거래부터 공유하는 이벤트 UUID |
| `TRZ_TR_DT` | 거래가 최초로 시작된 일자 |
| `TRZ_TR_TM` | 거래가 최초로 시작된 시각 |

`SEQUENCE_NUMBER`와 `METHOD_SEQUENCE_NUMBER`가 달라도 위 세 값이 같으면 동일 거래에서 파생된 중복 오류로 처리한다.

```mermaid
flowchart TD
    A["메서드 실행 실패"] --> B["EVLG.trz_method_log에 FAILED 저장"]
    B --> C{"동일 TRZ_EVENT_ID + TRZ_TR_DT + TRZ_TR_TM 오류 존재?"}
    C -->|"없음"| D["EVLG.error_trz_log에 최초 오류 상세 저장"]
    C -->|"있음"| E["EVLG.error_trz_log 저장 생략"]
```

저장 결과는 다음과 같다.

- 모든 실패 호출은 `EVLG.trz_method_log`에 각각 `FAILED`로 저장한다.
- `EVLG.error_trz_log`에는 동일 거래에서 최초로 발생한 오류 상세 한 건만 저장한다.
- 최초 오류를 발생시킨 `SEQUENCE_NUMBER`와 `METHOD_SEQUENCE_NUMBER`는 오류 행에 유지한다.
- 후속 오류는 별도 상세 행을 만들지 않지만 `EVLG.trz_method_log`를 통해 실패 시점, 메서드, Retry 시도 번호를 조회할 수 있다.
- 애플리케이션의 사전 존재 여부 조회와 DB의 `uq_error_trz_log_transaction` 유니크 제약을 함께 사용한다.

DB 제약 기준은 다음과 같다.

```sql
UNIQUE (trz_event_id, trz_tr_dt, trz_tr_tm)
```

예를 들어 시퀀스 `01`의 메서드 `03`과 시퀀스 `02`의 메서드 `01`이 동일 거래에서 실패하면 `EVLG.trz_method_log`에는 실패 실행 두 건이 남고, `EVLG.error_trz_log`에는 먼저 저장된 오류 상세 한 건만 남는다.

### 7.4 비동기 로그

반환값이 `CompletionStage`이면 메서드가 Future를 반환한 순간을 성공으로 기록하지 않는다. Future의 실제 완료 콜백에서 성공 또는 실패를 기록한다.

로그 저장은 별도 Executor와 `REQUIRES_NEW` 트랜잭션으로 처리하며, 로그 저장 실패가 원래 업무 결과를 변경하지 않도록 격리한다.

---

## 8. 거시경제 리포트 이벤트 흐름

```mermaid
sequenceDiagram
    participant API as MacroeconomicReportController
    participant Service as CreateMacroeconomicReportService
    participant PDF as MarkdownToPdfPort
    participant Publisher as ReliableEventPublisher
    participant Analysis as CollectMacroeconomicDataEventListener
    participant Report as GenerateMacroeconomicReportEventListener
    participant Email as SendMacroeconomicReportEmailEventListener

    API->>Service: 생성 요청
    Service->>PDF: 오늘 날짜 PDF 존재 조회
    alt 기존 PDF 존재
        Service-->>API: 202 + COMPLETED
    else PDF 없음
        Service->>Publisher: MacroeconomicDataRequestedEvent
        Service-->>API: 202 + ACCEPTED
        Publisher->>Analysis: 비동기 이벤트 전달
        Analysis->>Analysis: CNN / New York Fed 조회
        Analysis-->>Report: MacroeconomicDataCollectedEvent
        Report->>Report: Markdown 저장 및 PDF 변환
        Report-->>Email: MacroeconomicReportGeneratedEvent
        Email->>Email: 발송 신청 고객에게 PDF 발송
    end
```

리포트 ID는 다음 형식을 사용한다.

```text
yyyyMMdd-macroeconomic-report
```

기존 리포트 여부는 메모리 `Map`이 아니라 실제 PDF 저장소에서 확인한다. 따라서 결과가 무한히 누적되지 않으며 애플리케이션 재시작 후에도 기존 리포트를 인식한다.

정기 실행은 `MACROECONOMIC_REPORT_CRON`과 `MACROECONOMIC_REPORT_ZONE`으로 발송 시각을 설정하고,
`CUST.customer_scheduled_job`에서 `MACROECONOMIC_REPORT`를 신청한 고객만 수신자로 조회한다. 신청 고객이 없으면 스케줄 실행을 건너뛴다.
한국장과 미국장이 모두 휴장인 날에도 리포트 생성과 이메일 발송을 건너뛴다.
기본값은 매일 `08:00 Asia/Seoul`이다. 외부 데이터 조회는 각 Client의 `@RetryableOperation`, 이벤트 전달은
`ReliableEventPublisher.publishAsyncUnlimited()` 정책을 재사용한다. 이메일 발송 실패는 자동 재시도하지 않으며
`@EventTracked`와 이메일 발송 이력에 실패를 기록한다.

---

## 9. 포트폴리오 리포트 이벤트 흐름

```mermaid
sequenceDiagram
    participant API as PortfolioReportController
    participant Service as CreatePortfolioReportService
    participant Publisher as ReliableEventPublisher
    participant Trading as CollectPortfolioDataEventListener
    participant FXRequest as RequestPortfolioExchangeRateEventListener
    participant Snapshot as PortfolioDataSnapshotPort
    participant Exchange as CollectExchangeRateEventListener
    participant Report as GeneratePortfolioReportEventListener

    API->>Service: broker + accountSequence
    Service->>Publisher: PortfolioDataRequestedEvent
    Service-->>API: 202 + ACCEPTED + requestId
    Publisher->>Trading: 비동기 이벤트 전달
    Trading->>Trading: 계좌·잔액·보유 종목 조회
    Trading-->>FXRequest: PortfolioDataCollectedEvent
    FXRequest->>Snapshot: 포트폴리오 스냅샷 임시 저장
    FXRequest-->>Exchange: ExchangeRateRequestedEvent
    Exchange->>Exchange: USD/KRW 환율 조회
    Exchange-->>Report: ExchangeRateCollectedEvent
    Report->>Snapshot: requestId로 스냅샷 take
    Snapshot-->>Report: 조회와 동시에 삭제
    Report->>Report: Markdown 저장 및 PDF 변환
```

포트폴리오 중간 스냅샷은 이벤트 객체에 모든 데이터를 중복 전달하지 않고 환율 결과와 결합하기 위해 사용한다.

- 정상 처리 시 `take()`로 조회와 삭제를 원자적으로 수행한다.
- 후속 이벤트 실패로 소비되지 않은 데이터는 저장 후 10분 뒤 만료한다.
- 캐시 최대 크기는 1,000건이다.
- 애플리케이션 계층은 `PortfolioDataSnapshotPort`만 알고 Caffeine 구현은 출력 어댑터에 위치한다.

---

## 10. API 응답

리포트 생성 API는 파일 생성 완료를 기다리지 않고 HTTP `202 Accepted`를 반환한다.

포트폴리오 응답 예시는 다음과 같다.

```json
{
  "orgEventId": "...00",
  "trzEventId": "...01",
  "requestId": "...00",
  "brokerCode": "TOSS",
  "accountSequence": 2,
  "status": "ACCEPTED",
  "requestedAt": "2026-08-11T11:30:00Z"
}
```

거시경제 리포트는 오늘 날짜의 PDF가 이미 있으면 `COMPLETED`, 새 이벤트를 발행했으면 `ACCEPTED`를 반환한다.

---

## 11. 운영상 주의사항

현재 이벤트 시스템은 Spring 인프로세스 이벤트와 메모리 기반 비동기 Executor를 사용한다.

- 프로세스가 정상 실행 중인 동안에는 비동기 무제한 재시도로 전달을 계속 시도한다.
- 프로세스가 종료되면 실행 중인 Future와 아직 전달되지 않은 이벤트는 복구되지 않는다.
- 이벤트 체인을 재시도하면 이미 성공한 일부 작업이 다시 실행될 수 있으므로 리스너는 멱등성을 고려해야 한다.
- 다중 인스턴스 환경에서는 로컬 Caffeine 스냅샷을 다른 인스턴스가 조회할 수 없다.
- 영구적인 전달 보장이나 다중 인스턴스 처리가 필요하면 Transactional Outbox와 Kafka, RabbitMQ 같은 외부 메시지 브로커 도입을 검토한다.

```mermaid
flowchart LR
    DB["업무 트랜잭션 + Outbox"] --> Relay["Outbox Relay"]
    Relay --> Broker["Kafka / RabbitMQ"]
    Broker --> Consumer["멱등 Consumer"]
```

---

## 12. 구현 체크리스트

새 이벤트를 추가할 때 다음 항목을 확인한다.

- [ ] 이벤트가 `TraceableEvent`를 구현하는가?
- [ ] In Adapter 진입 함수에 `@EventTracked`를 선언했는가? (Controller·Scheduler는 `ORIGINAL`)
- [ ] 후속 이벤트에서 `NEXT`, 동일 단계 처리에서 `CURRENT`를 올바르게 선택했는가?
- [ ] 장시간 작업은 재시도 한도에 맞는 비동기 발행 함수와 HTTP `202 Accepted`를 사용하는가?
- [ ] 외부 API는 재시도 가능한 HTTP 상태만 지정했는가?
- [ ] 무제한 재시도는 비동기 함수에서만 사용하는가?
- [ ] 이벤트 리스너가 재실행되어도 중복 부작용이 발생하지 않는가?
- [ ] 임시 데이터 캐시에 TTL과 `maximumSize`가 설정되어 있는가?
- [ ] 영구 결과 존재 여부를 무제한 메모리 `Map`으로 관리하지 않는가?
- [ ] 성공과 실패 이벤트 로그가 모두 저장되는가?
