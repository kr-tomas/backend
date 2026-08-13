# 공유 메모리 (memory.md)

모든 에이전트가 작업 전 읽고, 결정이 생기면 append 한다.
포맷: `- [분류] 내용 — @agent, YYYY-MM-DD`
분류: `decision` | `assumption` | `todo` | `gotcha` | `context`

## 프로젝트 컨텍스트
- [context] Java 21 + Spring Boot 4.1 + Spring Modulith 모듈러 모놀리스. — @system, 2026-08-13
- [context] 모듈 경계: `application.port.in|command|result|event`만 외부 노출. — @system, 2026-08-13

## 결정 로그
<!-- 예: - [decision] 이벤트 발행은 ReliableEventPublisher만 사용. — @claude, 2026-08-13 -->
- [decision] `CLAUDE.md`에 `.ai/` 협업 규칙 준수를 명시. 작업 전 `AGENTS.md`·`.ai/README.md`·`.ai/memory.md` 필독. — @claude, 2026-08-13
- [decision] 증권사 공통 설정은 `broker.*`(주문 토글, 타임아웃), 증권사 전용은 `broker.<증권사>.*`에 둔다. 증권사가 늘어도 환경변수가 늘지 않게 한다. — @claude, 2026-08-13
- [decision] 외부 API Client의 오류 변환·응답 본문 검증은 Client마다 try/catch 하지 않고 증권사별 Executor(`TossApiExecutor`)에 모은다. — @claude, 2026-08-13

## 진행 중 / TODO
<!-- 예: - [todo] 이메일 도메인 검증 정책 문서화 (#12) — @codex, 2026-08-13 -->

## Gotcha (재발 방지)
<!-- 예: - [gotcha] H2 인메모리라 재기동 시 미완료 이벤트 유실, 리스너는 멱등. — @claude, 2026-08-13 -->
