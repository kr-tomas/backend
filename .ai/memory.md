# 공유 메모리 (memory.md)

모든 에이전트가 작업 전 읽고, 결정이 생기면 append 한다.
포맷: `- [분류] 내용 — @agent, YYYY-MM-DD`
분류: `decision` | `assumption` | `todo` | `gotcha` | `context`

## 프로젝트 컨텍스트
- [context] Java 21 + Spring Boot 4.1 + Spring Modulith 모듈러 모놀리스. — @system, 2026-08-13
- [context] 모듈 경계: `application.port.in|command|result|event`만 외부 노출. — @system, 2026-08-13

## 결정 로그
<!-- 예: - [decision] 이벤트 발행은 ReliableEventPublisher만 사용. — @claude, 2026-08-13 -->
- [decision] 애플리케이션 공통 `Clock`은 서버 타임존과 무관하게 `Asia/Seoul`을 사용한다. — @codex, 2026-08-13
- [decision] `CLAUDE.md`에 `.ai/` 협업 규칙 준수를 명시. 작업 전 `AGENTS.md`·`.ai/README.md`·`.ai/memory.md` 필독. — @claude, 2026-08-13
- [decision] 증권사 공통 설정은 `broker.*`(주문 토글, 타임아웃), 증권사 전용은 `broker.<증권사>.*`에 둔다. 증권사가 늘어도 환경변수가 늘지 않게 한다. — @claude, 2026-08-13
- [decision] 외부 API Client의 오류 변환·응답 본문 검증은 Client마다 try/catch 하지 않고 증권사별 Executor(`TossApiExecutor`)에 모은다. — @claude, 2026-08-13
- [decision] `@NonProductionProfile`과 이를 사용하는 클래스는 별도 단위 테스트 없이 컨벤션으로 관리하고, 공통 어노테이션·Controller·Config는 JaCoCo 제외 패턴으로 관리한다. — @codex, 2026-08-13
- [decision] 개발은 다른 AI Agent가 이어받을 수 있도록 완료된 프로세스 단위로 테스트 후 커밋하며, 서로 다른 작업 단위를 한 커밋에 섞지 않는다. — @codex, 2026-08-13
- [decision] 커밋할 때 현재 진행 중인 이슈의 TODO를 최신 상태로 기록한다. PR은 사용자가 요청할 때만 생성하며, 생성 시 해당 이슈의 TODO만 제거하고 다른 이슈의 TODO는 유지한다. — @codex, 2026-08-13
- [decision] 이슈 #25(주문 실행 안전장치)는 #14/#15/#16/#17의 공용 부품이다. `OrderExecutionGuard`(실행 차단), `ClientOrderId`(멱등키), `TossOrderApiExecutor`(재시도 없는 주문 전용 실행기), `OrderHistoryPort`/`OrderHistoryPersistenceAdapter`(`TRAD.order_history`)를 그대로 재사용하고, 같은 구조를 다시 만들지 않는다. 상세는 `docs/order_safety.md`. — @claude, 2026-08-14
- [decision] 주문은 운영 환경에서만 실제 API를 호출한다. `local`·`dev`에서는 `@NonProductionProfile` 가드가 실제 호출을 생략하고 99% 성공 응답, 1% `ORDER_SIMULATION_FAILED`를 반환한다. — @codex, 2026-08-13
- [decision] ~~이슈 #15 주문 정정은 별도 정정 이력에 원주문과 정정 주문 관계를 저장한다.~~ `TRAD.order_history` 단일 행 관리로 변경했다. — @codex, 2026-08-14
- [context] 이슈 #14는 main 반영과 전체 테스트 통과를 확인해 2026-08-14 종료했고, 이슈 #15 작업은 `feat/#15`와 Draft PR #32에서 진행한다. — @codex, 2026-08-14
- [decision] ~~주문과 주문 정정을 `TRAD.order_history` 단일 행에서 관리한다.~~ 주문과 정정은 PK 공유 1:1 테이블로 분리하며, 정정 API의 ID는 토스증권 발급 식별자를 사용한다. — @codex, 2026-08-14
- [context] 전체 물리 FK 관계 ERD는 `docs/database_erd.md`에서 관리하고, 컬럼 상세는 `docs/database_schema.md`에서 관리한다. — @codex, 2026-08-14
- [decision] 이슈 #16 주문 취소는 `TRAD.order_cancellation_history`를 주문과 PK 공유 1:1로 저장한다. 취소와 정정은 원주문 비관적 잠금 후 상대 작업의 진행 상태를 확인해 충돌을 차단한다. — @codex, 2026-08-15
- [context] 모든 HTTP API의 IntelliJ IDEA 실행 예시는 프로젝트 루트 `http-client/`에서 관리하며, 공통 비민감 값은 `http-client.env.json`의 `local` 환경에 둔다. — @codex, 2026-08-15
- [decision] 주식 주문은 `POST /api/v1/trading/orders`로 동기 접수한 뒤 `202 Accepted`를 반환한다. 이력은 실제 API 또는 모의 주문 전에 `READY`, 결과 수신 후 `SUCCESS`/`FAILED`로 갱신한다. — @codex, 2026-08-13
- [decision] 이슈 #30 계좌는 독립 `account` 모듈과 `ACCT` 스키마로 분리하고, `ManageAccountUseCase` → `ManageAccountService` → `AccountPort` → 영속 Adapter 헥사고날로 구성한다. — @codex, 2026-08-13
- [decision] 계좌는 증권사에 등록된 `BROKERAGE` 계좌와 그 계좌를 논리적으로 분리한 `VIRTUAL` 계좌로 구분한다. 가상 계좌는 실제 계좌만 참조하며 거래 내역에는 실제 계좌번호를 저장한다. — @codex, 2026-08-13
- [decision] 계좌번호는 최대 20자, 종목 심볼은 최대 6자로 제한하고 계좌 보유·거래 마켓은 enum으로 관리한다. — @codex, 2026-08-13
- [decision] 범용 계좌 `attributes`는 제거하고, 토스증권 계좌 일련번호는 `ACCT.toss_brokerage_account` 상세 테이블에 명시적으로 저장한다. 키움증권·한국투자증권 전용 필드는 요구사항이 확인될 때 추가한다. — @codex, 2026-08-13
- [decision] 주문 이력의 방향은 `OrderSide`, 주문 방식은 `OrderType` enum으로 관리하고, 종목은 `Symbol` 값 객체와 JPA `SymbolConverter`로 VARCHAR(6)에 저장한다. — @codex, 2026-08-13
- [context] 전체 데이터베이스 테이블·컬럼·관계 명세는 `docs/database_schema.md`에서 관리하고 스키마 변경 시 함께 수정한다. — @codex, 2026-08-13
- [decision] `ClientOrderId`는 서버가 `broker.code()(4자) + CompactUuid.compact(orgEventId)(32자)`로 생성한다. `OrderHistoryEntity.clientOrderId`는 `@Id` 제약상 `AttributeConverter`를 쓸 수 없어 raw `String`으로 저장하고, Adapter 경계(`OrderHistoryPersistenceAdapter`)에서 `.value()`로 변환한다. — @claude, 2026-08-14
- [decision] `AccountEntity.accountId`는 `ManageAccountCommand`에서 받지 않고 `AccountPersistenceAdapter`가 `UUID.randomUUID()`로 생성해 반환한다. `ManageAccountUseCase`의 register 계열 메서드는 `void`가 아닌 생성된 `UUID`를 반환한다. — @claude, 2026-08-14
- [decision] ~~`AccountHoldingEntity`는 surrogate PK 없이 `(accountId, market, symbol)` 복합키를 `@IdClass(AccountHoldingId.class)`(record)로 사용한다.~~ PR #31 리뷰에 따라 `@EmbeddedId`로 변경했다. (2026-08-14) — @claude, 2026-08-14
- [decision] `Currency`(`common.currency`)는 account 모듈 전 엔티티·Command와 `trading.OrderHistoryEntity`/`RecordOrderHistoryCommand`까지 전역 적용했다(`@Enumerated(STRING)`, raw `String` 폐지). — @claude, 2026-08-14
- [decision] ~~PR #31 리뷰에 따라 `ClientOrderId`는 `broker code(4) + yyyyMMddHHmmss(14) + UUID 기반 난수(18)`의 36자로 생성한다.~~ 밀리초(3), Base36 노드 ID(2), 시퀀스(4), SecureRandom 난수(9) 구조로 변경했다. `OrderHistoryEntity`는 `@EmbeddedId`로 저장한다. (2026-08-14) — @codex, 2026-08-14
- [decision] 프로덕션 코드의 복합 분기는 `is`, `has`, `can`으로 시작하는 의미 중심 boolean 함수로 분리한다. 단순 null 확인·단일 비교와 테스트 코드는 예외다. — @codex, 2026-08-14
- [decision] 사용자가 커밋과 푸시를 요청하면 검증된 프로세스 단위로 커밋하고 현재 작업 브랜치를 원격에 푸시한다. 사용 가능 토큰이 5% 미만이면 `.ai/handoffs/YYYY-MM-DD-issue-N.md`에 진행 상황과 후속 명령을 기록하고 작업을 종료한다. — @codex, 2026-08-15

## 진행 중 / TODO
<!-- 예: - [todo] 이메일 도메인 검증 정책 문서화 (#12) — @codex, 2026-08-13 -->
- [context] 시장 운영 정보(KR/US) 도메인·UseCase·토스 캘린더 연동·조회 API와 테스트·문서가 구현되었고 `./gradlew test` 및 JaCoCo 100% 검증을 통과했다. — @codex, 2026-08-13
- [context] 이슈 #21 토스증권 시세 조회(현재가·캔들·체결·호가·가격 제한), 공통 결과 변환과 현재가·캔들 캐시를 `feat/#21`에서 구현했다. — @codex, 2026-08-13
- [todo] 이슈 #21 시세 조회 HTTP API와 문서 구현 및 `./gradlew test` 검증 완료. 원격 브랜치 반영이 남았다. — @codex, 2026-08-13
- [context] 이슈 #23 토스증권 종목 정보 조회(종목 기본 정보·전체 상장 종목·투자 유의 종목), 공통 결과 변환과 종목 기본 정보·전체 상장 종목 캐시를 `feat/#23`에서 구현했다. HTTP API·문서 포함, `./gradlew test` 및 JaCoCo 100% 검증 통과. 신용거래·대차·공매도 등 수급 데이터는 범위 밖(후속 이슈). — @claude, 2026-08-14
- [context] 이슈 #25 구현 완료(`ClientOrderId`, `OrderRequestStatus`, `OrderExecutionGuard`, `TossOrderApiExecutor`, `RecordOrderHistoryCommand`, `OrderHistoryPort`/`OrderHistoryPersistenceAdapter`/`OrderHistoryEntity`, `TRAD.order_history` 스키마). `./gradlew test` 및 JaCoCo 100% 통과. `@NonProductionProfile` 검증 진입점은 #14 범위. — @claude, 2026-08-14
- [context] 이슈 #30 독립 계좌 모듈, 실제·가상 계좌, 토스 계좌 일련번호, 보유 주식·거래 내역 저장과 통합 테스트를 구현했다. 회계용 일별 거래내역서(차변/대변)는 별도 이슈 범위다. — @codex, 2026-08-13
- [context] 이슈 #17 주문 목록·상세 조회 API, 토스 커서 조회, 내부 주문·정정·취소 관계 결합과 문서를 `feat/#17`에 구현하고 `./gradlew --no-daemon test` 및 JaCoCo 100% 검증을 통과했다. — @codex, 2026-08-15

## Gotcha (재발 방지)
<!-- 예: - [gotcha] H2 인메모리라 재기동 시 미완료 이벤트 유실, 리스너는 멱등. — @claude, 2026-08-13 -->
- [gotcha] Hibernate는 `@Id` 필드에 `AttributeConverter`(`@Convert`)를 금지한다("'AttributeConverter' not allowed for attribute ... annotated '@jakarta.persistence.Id'", `ApplicationContext` 로딩 자체가 실패). 값 객체를 PK로 쓰려면 엔티티 필드는 raw 타입(`String` 등)으로 두고 Adapter 경계에서 변환한다(`AccountEntity.accountId` 패턴 참고). — @claude, 2026-08-14
