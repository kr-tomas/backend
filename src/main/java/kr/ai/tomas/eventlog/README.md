# EventLog Hexagonal

이벤트 실행 이력의 성공·실패 저장과 로컬 환경의 이벤트 송수신 추적을 담당하는 헥사고날 모듈입니다. 업무 이벤트의 생성과 발행은 Common Event 기능이 담당하고, 관측과 영속화는 이 모듈이 담당합니다.

## 패키지 구조

```text
eventlog
├── adapter
│   ├── in/aop
│   │   ├── EventLoggingAspect.java
│   │   ├── EventCallLoggingAspect.java
│   │   └── EventLogValueFormatter.java
│   └── out/persistence
├── application
│   ├── command
│   ├── port/in
│   ├── port/out
│   └── service
├── config
└── domain
```

## 기능 구분

### 이벤트 실행 이력 저장

`EventLoggingAspect`는 `@EventTracked` 함수에서 구성된 추적 컨텍스트를 로그로 기록하고, 성공과 실패 실행 정보를 Application Port로 전달합니다. 호출 진입 시 메서드 순번과 span을 생성하므로 중첩 호출 관계와 실제 호출 순서를 확인할 수 있습니다. `RecordEventExecutionService`는 별도 비동기 트랜잭션에서 원거래, 거래 이벤트, 메서드 실행, 실패 상세를 저장합니다.

모든 이벤트 로그 테이블은 서비스 코드와 동일한 `EVLG` 스키마에서 관리합니다.

```text
EVLG.org_event_log 1 ── N EVLG.trz_event_log
    1 ── N EVLG.trz_method_log 1 ── 0..1 EVLG.error_trz_log
```

- `EVLG.trz_event_log`는 이벤트 시퀀스별 한 행이며 발행 서비스와 실제 처리 서비스를 구분합니다.
- `EVLG.trz_method_log`는 함수 실행 결과, 호출 순번, span, 부모 span, Retry 시도 번호와 소요시간을 저장합니다.
- `EVLG.error_trz_log`는 동일한 거래 UUID·일자·시간에서 최초로 실패한 메서드에만 연결되며, 후속 시퀀스의 중복 오류 상세는 저장하지 않습니다.

### 이벤트 송수신 콘솔 추적

`EventCallLoggingAspect`는 `local` Profile에서만 공통 이벤트 발행기와 Spring `@EventListener` 경계를 추적합니다.

```text
EVENT >>>>> REQ callId=EVT-00000001, sequence=01, depth=0, sender=ReliableEventPublisher.publishAsync, event=ReportRequestedEvent, payload=...
EVENT <<<<< RES callId=EVT-00000001, sequence=02, depth=1, receiver=ReportEventListener.receive, event=ReportRequestedEvent, payload=...
```

- 송신은 `>>>>> REQ`, 수신은 `<<<<< RES`로 기록합니다.
- 동일 이벤트 체인은 `callId`, `sequence`, `depth`로 순서를 확인합니다.
- 리스너 반환 이벤트는 `AUTO_PUBLISH`로 기록합니다.
- 성공, 실패, 비동기 완료 결과와 소요시간을 기록합니다.
- Payload는 `EventLogValueFormatter`로 마스킹하고 크기를 제한합니다.
- 이벤트 로그 포매터는 `eventlog` 내부에 있어 Common Logging 설정에 의존하지 않습니다.

## 활성화

```yaml
logging:
  level:
    kr.ai.tomas.eventlog.adapter.in.aop.EventCallLoggingAspect: DEBUG
```

```shell
SPRING_PROFILES_ACTIVE=local ./gradlew bootRun
```

## 의존성 및 이동

- 내부 의존성: Common Event, Common Exception
- 외부 의존성: Spring AOP, Spring Async, Spring Transaction, Spring Data JPA, Caffeine, SLF4J, Lombok
- 다른 프로젝트로 옮길 때 Entity와 스키마, 공통 이벤트 발행기 Pointcut, 오류 코드 체계를 함께 조정합니다.
