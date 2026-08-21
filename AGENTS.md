# Repository Guidelines

## Project Structure & Module Organization

TOMAS is a Java 21 modular monolith built with Spring Boot 4.1 and Spring Modulith. Application modules live under `src/main/java/kr/ai/tomas/`: `trading`, `analysis`, `exchange`, `reporting`, `notification`, `eventlog`, `common`, and `infrastructure`. Each top-level package represents one application module, with boundaries declared in `package-info.java` using `@ApplicationModule`.

Keep module internals organized as `adapter.in → application.port.in → application.service → domain`; outbound dependencies follow `application.port.out ← adapter.out`. Tests mirror production packages under `src/test/java/kr/ai/tomas/`. Configuration, fonts, and images belong in `src/main/resources/`; architecture and convention documents belong in `docs/`.

## Build, Test, and Development Commands

- `./gradlew test`: runs all JUnit 5 tests, JaCoCo reporting, coverage checks, and module-boundary verification.
- `./gradlew test --tests 'kr.ai.tomas.reporting...ServiceTest'`: runs one test class.
- `./gradlew test --tests '*ServiceTest.포트폴리오리포트생성을요청하면*'`: runs one test method.
- `SPRING_PROFILES_ACTIVE=local ./gradlew bootRun`: starts the application with local configuration.
- `./gradlew build`: compiles, tests, and packages the application.

## Coding Style & Naming Conventions

Follow `docs/convetion.md`, the Naver Java conventions, and existing tab indentation. No formatter or linter is configured, so preserve nearby formatting manually. Use role-based suffixes such as `Controller`, `Service`, `Repository`, `Client`, `Config`, `Request`, `Response`, and `Exception`. Annotate beans with `@UseCase`, `@Adapter`, or `@Client`; use `@NonProductionProfile` for non-production beans.

Only expose cross-module APIs through `application.port.in`, `application.command`, `application.result`, or `event`. Do not import another module's domain, service, adapter, persistence, or outbound-port internals.

## Testing Guidelines

Use JUnit 5 and descriptive Korean test names, for example `포트폴리오리포트생성을요청하면_보고서를생성한다`. JaCoCo line coverage must remain at 100%. `TomasApplicationTests` also runs `modules.verify()`, so module-boundary violations fail the build.

## Commit & Pull Request Guidelines

Use `Type(#issue): 제목`, for example `Feat(#12): 이메일 도메인 검증 정책 구현`. Follow `.github/PULL_REQUEST_TEMPLATE.md`; link the issue, explain the purpose, summarize API, DB, and infrastructure changes, record test results, and attach screenshots or logs when relevant. Remove debug code, unfinished comments, and secrets before review.

## Event Processing

Long-running work returns `202 Accepted` with a `requestId`, then continues through events. Publish events through `ReliableEventPublisher.publish()` or `publishAsync()`, not directly through `ApplicationEventPublisher`.

## AI Agent 협업 (`.ai/`)

프로젝트 루트의 `.ai/` 폴더는 모든 AI Agent(Claude Code, Codex CLI 등)와 사람이 공유하는 협업 공간이다. 작업을 시작하기 전에 반드시 `.ai/README.md`와 `.ai/memory.md`를 먼저 읽고, 새로운 결정·전제·후속 작업이 생기면 `.ai/memory.md`에 append 한다.

- 위치: 항상 프로젝트 루트의 `.ai/`. 하위로 이동 금지.
- 공유: `.ai/` 하위 파일은 Git에 커밋해 팀·에이전트가 공유한다(`scratch/` 제외).
- 메모리: `.ai/memory.md`는 공유 장기 메모리다. 포맷은 `- [분류] 내용 — @agent, YYYY-MM-DD`, 분류는 `decision | assumption | todo | gotcha | context`.
- 메모리 정리: `진행 중 / TODO` 항목은 작업이 완료되면 즉시 제거한다. 결정 로그는 현재 유효한 결정만 남기고, 폐기되거나 여러 차례 변경되어 읽는 데 방해되는 과거 내용은 제거한다.
- 커밋: 다른 AI Agent가 이어받을 수 있도록 완료된 프로세스 단위로 테스트 후 커밋하고, 서로 다른 작업 단위를 한 커밋에 섞지 않는다.
- Git 반영: AI Agent는 사용자 재승인 없이 검증된 프로세스 단위로 커밋하고 현재 작업 브랜치를 원격에 푸시한다. 새 작업 브랜치의 첫 변경을 커밋하면 즉시 푸시하고 변경점과 진행 상태를 확인할 수 있는 Draft PR을 생성하며, 작업 완료 후 최종 변경 내용과 테스트 결과로 PR 본문을 업데이트한다.
- 토큰 한계: 사용 가능한 토큰이 5% 미만이면 새 작업을 시작하지 않는다. 진행 상황, 변경 파일, 검증 결과, 남은 작업과 다음 실행 명령을 `.ai/handoffs/YYYY-MM-DD-issue-N.md`에 정리하고 `.ai/memory.md`에 문서 경로를 남긴 뒤 작업을 종료한다.
- 우선순위: 규칙 충돌 시 `AGENTS.md` > `CLAUDE.md` > `.ai/memory.md` > 에이전트 기본값.
- 금지: 토큰·개인정보·실계좌 키 등 비밀 정보는 기재하지 않는다.
