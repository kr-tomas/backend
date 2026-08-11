# Event Trace and Publisher

Spring 인프로세스 이벤트의 식별자 생성, 추적 정보 전파, 동기·비동기 발행을 담당합니다. 업무 이벤트 클래스 자체는 각 업무 모듈의 `event` 패키지에 둡니다.

## 구성요소

- `EventId`, `EventTrace`: 원거래 ID와 트랜잭션 이벤트 ID 값 객체
- `EventIdGenerator`: 시간, 서비스 코드, UUID, 순번을 조합한 ID 생성
- `EventServiceCode`: 이벤트를 발행한 서비스 코드
- `EventTraceContext`: 현재 스레드의 이벤트 추적 스택
- `TraceableEvent`: 추적 가능한 업무 이벤트 계약
- `EventTraceAspect`: `@EventTracked` 함수의 추적 정보 생성·전파
- `ReliableEventPublisher`: 재시도 정책을 적용한 동기·비동기 이벤트 발행
- `annotation`: 이벤트 추적 전파 방식과 추적 대상 어노테이션
- `exception`: 이벤트 오류 코드와 예외

## 사용 예시

```java
@EventTracked(
    serviceCode = EventServiceCode.REPORTING,
    propagation = EventTracePropagation.ORIGINAL
)
public ReportRequestResult createReport() {
    EventTrace trace = eventTraceContext.current();
    reliableEventPublisher.publishAsync(new ReportRequestedEvent(trace));
    return ReportRequestResult.accepted(trace.orgEventIdValue());
}
```

## ID 규칙

```text
yyyyMMddHHmmssSS + 서비스 코드 4자리 + UUID 32자리 + 순번 2자리
```

- 원거래 ID 순번은 `00`입니다.
- 최초 트랜잭션 이벤트 ID 순번은 `01`입니다.
- 후속 이벤트는 원거래 ID를 유지하면서 트랜잭션 순번을 증가시킵니다.

## 의존성 및 이동

- 내부 의존성: `common.exception`, `common.retry`
- 외부 의존성: Spring Context, Spring AOP, Spring Web, Lombok
- 대상 프로젝트의 서비스 코드는 `EventServiceCode`에 맞게 변경합니다.
- 이벤트 로그 DB 저장은 별도 `eventlog` 모듈의 책임이며 이 기능에 포함되지 않습니다.
