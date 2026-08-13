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

## 진행 중 / TODO
<!-- 예: - [todo] 이메일 도메인 검증 정책 문서화 (#12) — @codex, 2026-08-13 -->
- [context] 시장 운영 정보(KR/US) 도메인·UseCase·토스 캘린더 연동·조회 API와 테스트·문서가 구현되었고 `./gradlew test` 및 JaCoCo 100% 검증을 통과했다. — @codex, 2026-08-13
- [context] 이슈 #21 토스증권 시세 조회(현재가·캔들·체결·호가·가격 제한), 공통 결과 변환과 현재가·캔들 캐시를 `feat/#21`에서 구현했다. — @codex, 2026-08-13
- [todo] 이슈 #21 시세 조회 HTTP API와 문서 구현 및 `./gradlew test` 검증 완료. 원격 브랜치 반영이 남았다. — @codex, 2026-08-13
- [context] 이슈 #23 토스증권 종목 정보 조회(종목 기본 정보·전체 상장 종목·투자 유의 종목), 공통 결과 변환과 종목 기본 정보·전체 상장 종목 캐시를 `feat/#23`에서 구현했다. HTTP API·문서 포함, `./gradlew test` 및 JaCoCo 100% 검증 통과. 신용거래·대차·공매도 등 수급 데이터는 범위 밖(후속 이슈). — @claude, 2026-08-14
- [context] 이슈 #25 구현 완료(`ClientOrderId`, `OrderRequestStatus`, `OrderExecutionGuard`, `TossOrderApiExecutor`, `RecordOrderHistoryCommand`, `OrderHistoryPort`/`OrderHistoryPersistenceAdapter`/`OrderHistoryEntity`, `TRAD.order_history` 스키마). `./gradlew test` 및 JaCoCo 100% 통과. `@NonProductionProfile` 검증 진입점은 #14 범위. — @claude, 2026-08-14
- [todo] 이슈 #30(계좌·보유 주식·거래 내역 테이블, 서브 계좌 지원) 생성됨. 회계용 일별 거래내역서(차변/대변)는 #30 이후 별도 이슈로 진행 예정. — @claude, 2026-08-14

## Gotcha (재발 방지)
<!-- 예: - [gotcha] H2 인메모리라 재기동 시 미완료 이벤트 유실, 리스너는 멱등. — @claude, 2026-08-13 -->
