# Retry

일시적인 외부 통신 장애와 이벤트 발행 실패를 어노테이션 기반으로 재시도합니다. 호출 코드에 반복문이나 `Thread.sleep()`을 직접 작성하지 않도록 재시도 정책을 한곳에서 관리합니다.

## 구성요소

- `annotation/RetryableOperation`: 횟수, 즉시 재시도, 백오프, 상태 코드, 실행 모드 설정
- `RetryAspect`: 동기·비동기 재시도 실행
- `RetryExecutionMode`: `SYNC`, `ASYNC` 실행 방식
- `RetrySleeper`: 테스트 가능한 대기 추상화
- `RetryContextPropagator`: 비동기 작업에 선택적으로 컨텍스트를 전달하는 확장 계약
- `config/RetryConfig`: 대기 구현과 가상 스레드 Executor
- `exception`: 잘못된 설정과 대기 실패 오류

## 기본 정책

```text
최초 호출 → 즉시 → 즉시 → 1초 → 2초 → 4초
```

```java
@RetryableOperation(
    retryableStatusCodes = {429, 500, 502, 503, 504},
    retryableExceptions = RestClientException.class
)
public ExternalResponse request() {
    return client.request();
}
```

비동기 모드는 `CompletableFuture`를 반환해야 하며, 무제한 재시도는 비동기 모드에서만 사용할 수 있습니다.

## 의존성 및 이동

- 내부 의존성: `common.exception`
- 외부 의존성: Spring AOP, Spring Context, Spring Web, Lombok
- 이벤트 기능의 `EventTraceContext`가 `RetryContextPropagator`를 구현합니다. 다른 프로젝트에서는 보안 컨텍스트나 MDC처럼 전달할 컨텍스트에 맞는 구현체를 주입합니다.
- Executor Bean 이름 `retryExecutor`가 다른 Bean과 충돌하지 않는지 확인합니다.
