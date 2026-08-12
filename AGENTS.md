# Repository Guidelines

## Project Structure & Module Organization

TOMAS is a Java 21 modular monolith built with Spring Boot 4.1 and Spring Modulith. Application modules live under `src/main/java/kr/ai/tomas/`: `trading`, `analysis`, `exchange`, `reporting`, `email`, `eventlog`, `common`, and `infrastructure`. Each top-level package represents one application module, with boundaries declared in `package-info.java` using `@ApplicationModule`.

Keep module internals organized as `adapter.in → application.port.in → application.service → domain`; outbound dependencies follow `application.port.out ← adapter.out`. Tests mirror production packages under `src/test/java/kr/ai/tomas/`. Configuration, fonts, and images belong in `src/main/resources/`; architecture and convention documents belong in `docs/`.

## Build, Test, and Development Commands

- `./gradlew test`: runs all JUnit 5 tests, JaCoCo reporting, coverage checks, and module-boundary verification.
- `./gradlew test --tests 'kr.ai.tomas.reporting...ServiceTest'`: runs one test class.
- `./gradlew test --tests '*ServiceTest.포트폴리오리포트생성을요청하면*'`: runs one test method.
- `SPRING_PROFILES_ACTIVE=local ./gradlew bootRun`: starts the application with local configuration.
- `./gradlew build`: compiles, tests, and packages the application.

## Coding Style & Naming Conventions

Follow `docs/Convetion.md`, the Naver Java conventions, and existing tab indentation. No formatter or linter is configured, so preserve nearby formatting manually. Use role-based suffixes such as `Controller`, `Service`, `Repository`, `Client`, `Config`, `Request`, `Response`, and `Exception`. Annotate beans with `@UseCase`, `@Adapter`, or `@Client`; use `@NonProductionProfile` for non-production beans.

Only expose cross-module APIs through `application.port.in`, `application.command`, `application.result`, or `event`. Do not import another module's domain, service, adapter, persistence, or outbound-port internals.

## Testing Guidelines

Use JUnit 5 and descriptive Korean test names, for example `포트폴리오리포트생성을요청하면_보고서를생성한다`. JaCoCo line coverage must remain at 100%. `TomasApplicationTests` also runs `modules.verify()`, so module-boundary violations fail the build.

## Commit & Pull Request Guidelines

Use `Type(#issue): 제목`, for example `Feat(#12): 이메일 도메인 검증 정책 구현`. Follow `.github/PULL_REQUEST_TEMPLATE.md`; link the issue, explain the purpose, summarize API, DB, and infrastructure changes, record test results, and attach screenshots or logs when relevant. Remove debug code, unfinished comments, and secrets before review.

## Event Processing

Long-running work returns `202 Accepted` with a `requestId`, then continues through events. Publish events through `ReliableEventPublisher.publish()` or `publishAsync()`, not directly through `ApplicationEventPublisher`.
