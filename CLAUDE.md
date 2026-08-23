# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## 프로젝트 개요

TOMAS(Trading Operations & Market Analytics System)는 증권사 API와 AI를 결합해 시장 분석, 포트폴리오 평가, 리포트(Markdown → PDF) 생성 및 이메일 전송을 자동화하는 Spring Boot 애플리케이션이다. Java 21 / Spring Boot 4.1 / Spring Modulith 2.1 / Gradle 기반이며, 현재는 단일 프로세스 모듈형 모놀리식이다.

## AI Agent 협업 규칙 (필수)

이 저장소는 여러 AI Agent와 사람이 같은 규칙·같은 메모리로 협업한다. **작업을 시작하기 전에 루트 `AGENTS.md`와 `.ai/README.md`, `.ai/memory.md`를 반드시 먼저 읽고 그 규칙을 따른다.**

- 규칙 충돌 시 우선순위: `AGENTS.md` > `CLAUDE.md` > `.ai/memory.md` > 에이전트 기본값.
- 아키텍처 결정, 규칙 변경, 재발 방지 사항, "다음에 이어서 할 일"이 생기면 `.ai/memory.md`에 한 줄로 append 한다. 포맷은 `- [분류] 내용 — @agent, YYYY-MM-DD`, 분류는 `decision | assumption | todo | gotcha | context`, 서명은 `@claude`.
- `진행 중 / TODO` 항목은 완료 즉시 제거한다. 결정 로그는 현재 유효한 결정만 남기고, 폐기되거나 여러 차례 변경되어 읽는 데 방해되는 과거 내용은 제거한다. 근거·대안이 긴 결정은 `.ai/decisions/YYYY-MM-DD-slug.md`로 분리한다.
- `.ai/` 하위는 Git에 커밋해 공유한다(`.ai/scratch/` 제외). 토큰·개인정보·실계좌 키는 기재하지 않는다.
- 세션 한정 잡담이나 이미 코드·Git 이력에 남는 사실은 `.ai/memory.md`에 적지 않는다.
- 사용자 재승인 없이 검증된 프로세스 단위로 커밋하고 현재 작업 브랜치를 원격에 푸시한다. 새 작업 브랜치의 첫 변경을 커밋하면 즉시 푸시하고 변경점과 진행 상태를 확인할 수 있는 Draft PR을 생성하며, 작업 완료 후 최종 변경 내용과 테스트 결과로 PR 본문을 업데이트한다.
- 사용 가능한 토큰이 5% 미만이면 새 작업을 시작하지 않고 `.ai/handoffs/YYYY-MM-DD-issue-N.md`에 진행 상황·변경 파일·검증 결과·남은 작업·다음 명령을 기록한다. `.ai/memory.md`에 문서 경로를 남긴 뒤 작업을 종료한다.

## 빌드 및 실행

```shell
# 전체 테스트 (test → jacocoTestReport → jacocoTestCoverageVerification 순으로 연쇄 실행)
./gradlew test

# 단일 테스트 클래스 / 단일 테스트 함수
./gradlew test --tests 'kr.ai.tomas.reporting.application.service.CreatePortfolioReportServiceTest'
./gradlew test --tests '*CreatePortfolioReportServiceTest.포트폴리오리포트생성을요청하면*'

# 애플리케이션 실행 (datasource가 local/dev 프로필에만 정의되어 있으므로 프로필 지정 필수)
SPRING_PROFILES_ACTIVE=local ./gradlew bootRun

./gradlew build
```

- 별도의 lint/formatter 플러그인은 없다. 스타일은 `docs/Convetion.md`(네이버 Java 컨벤션 기반, 탭 들여쓰기)를 따른다.
- JaCoCo 라인 커버리지 기준은 **100%** 이며 미달 시 빌드가 실패한다. 제외 패턴은 `build.gradle`의 `jacocoExcludePatterns` 참고 (Config, Request/Response, Dto, Command, Result, Exception, ErrorCode, annotation, logging 등).
- HTML 리포트: `build/reports/jacoco/test/html/index.html`
- `TomasApplicationTests`가 Modulith 경계 검증(`modules.verify()`)과 `docs/spring-modulith` 문서 생성을 수행한다. 모듈 경계를 어기면 이 테스트가 실패한다.

## 아키텍처

### 모듈 구성 (Spring Modulith)

`kr.ai.tomas` 하위 최상위 패키지 = 하나의 Application Module. 경계는 `package-info.java`의 `@ApplicationModule(allowedDependencies = ...)`로 선언되어 있고 테스트로 강제된다.

| 모듈 | 책임 |
| --- | --- |
| `account` | 실제·가상 계좌, 보유 종목과 거래 내역 관리 |
| `agent` | LLM 세션, 메시지 이력, OpenAI·Claude·Gemini 연동 |
| `analysis` | 거시경제 데이터 수집 (CNN Fear&Greed, New York Fed 기준금리) |
| `customer` | 고객, 증권사 인증정보, LLM·자동매매·정기 작업 설정 |
| `trading` | 토스증권 조회·주문, 시장 일정, 자동매매 |
| `exchange` | 환율 조회 (Naver) |
| `reporting` | Markdown 문서 생성, PDF 변환, 리포트 이메일 요청 |
| `notification` | 알림 채널(현재 이메일) 메시지 구성, SMTP 발송, 발송 이력 저장 |
| `eventlog` | 이벤트 실행 로그 저장, 이벤트 송수신 AOP 로깅 |
| `common` | OPEN 모듈. 어노테이션, 이벤트 추적, 재시도, 로깅, 공통 persistence/time |
| `infrastructure` | 기술 Bean만 제공 (RestTemplate, Caffeine, Jackson serializer) |

- 다른 모듈에 공개하는 것은 `application.port.in`, `application.command`, `application.result`, `event`뿐이다. `domain`, `application.service`, `application.port.out`, `adapter`, `config`, `persistence`는 모듈 외부에서 참조 금지.
- 이벤트 패키지는 `@NamedInterface("events")`, notification 공개 API는 `@NamedInterface("api")`로 노출한다. 새 크로스모듈 공개 지점을 만들면 Named Interface와 대상 모듈의 `allowedDependencies`를 함께 수정해야 한다.
- 모듈 간 동기 통신은 상대 모듈의 Public UseCase, 후속 처리는 이벤트로 한다. 다른 모듈의 Service/Entity/Repository/Client 직접 참조 금지.

### 모듈 내부 (헥사고날)

```
adapter.in(api, event, aop) → application.port.in → application.service → domain
                                                  → application.port.out ← adapter.out(broker, persistence, cache, smtp, 파일)
```

- Application Service는 Port 인터페이스에만 의존한다. RestTemplate, JpaRepository, Caffeine, 파일 시스템은 전부 `adapter.out` 안에서만 사용한다.
- DB도 외부 세계로 취급한다. Entity와 Domain을 분리하고 Application Service는 Repository를 직접 참조하지 않는다.
- Bean 스테레오타입은 `common.annotation`의 `@UseCase`, `@Adapter(type = IN|OUT)`, `@Client`를 사용한다.
- 운영에 노출하지 않을 Controller/Bean은 `@Profile` 문자열 대신 `@NonProductionProfile`(현재 `local`, `dev` 허용)을 사용한다.

### 이벤트 처리 (핵심)

리포트 생성 같은 장시간 작업은 API가 결과를 기다리지 않고 `202 Accepted` + requestId를 반환한 뒤, 이벤트 체인으로 처리한다. 대표 흐름:

```
CreatePortfolioReportService → PortfolioDataRequestedEvent
  → trading.CollectPortfolioDataEventListener → PortfolioDataCollectedEvent
  → reporting.RequestPortfolioExchangeRateEventListener (스냅샷 임시 저장) → ExchangeRateRequestedEvent
  → exchange.CollectExchangeRateEventListener → ExchangeRateCollectedEvent
  → reporting.GeneratePortfolioReportEventListener (스냅샷 take → Markdown/PDF 생성)
```

- 발행은 `ApplicationEventPublisher`가 아니라 `ReliableEventPublisher`의 `publish()` / `publishAsync()`(최대 5회 재시도) / `publishAsyncUnlimited()`(전달 보장 우선, ASYNC 전용)를 사용한다.
- 이벤트와 Command는 `TraceableEvent`를 구현한다. `adapter.in`의 모든 진입 함수는 `@EventTracked`를 선언해 이벤트 로그를 남기며, Controller·Scheduler는 `ORIGINAL`, 이벤트 리스너는 `NEXT` 또는 `CURRENT`, Application Service는 `REQUIRED`를 사용한다.
- 이벤트 ID 형식: `yyyyMMddHHmmssSS(16) + 서비스코드(4) + UUID(32) + 순번(2)`. 원거래는 `00`, 최초 트랜잭션은 `01`.
- 추적 식별자는 `event.traceOrgEventIdValue()`처럼 의미 단위 접근 함수로 조회하고 `event.trace().orgEventId().value()` 같은 연속 탐색을 하지 않는다.
- 재시도는 `@RetryableOperation`으로 선언한다. 호출부에 반복문/`Thread.sleep()`을 직접 쓰지 않는다. 기본 정책: 최초 호출 → 즉시 ×2 → 1s → 2s → 4s, 재시도 대상 상태 코드는 `429`, `500`.
- Spring 인프로세스 이벤트 + 메모리 Executor이므로 프로세스 종료 시 미완료 이벤트는 유실된다. 리스너는 멱등해야 한다.
- 상세는 `docs/event_process.md`.

### 영속성 및 캐시

- `local`은 H2 인메모리, `dev`·`prod`는 PostgreSQL을 사용하며 모두 `schema.sql`(`spring.jpa.hibernate.ddl-auto=validate`)을 기준으로 검증한다. 스키마 변경 시 `src/main/resources/schema.sql`을 직접 수정한다.
- 업무 이력 테이블은 소유 서비스의 4자리 서비스 코드를 스키마명으로 쓴다 (`EVLG` 이벤트 로그, `NOTI` 이메일 발송 이력). Entity에 `@Table(schema = "...")` 명시.
- `ObjectId`와 업무 식별자는 하이픈 포함 36자 문자열로 저장하고, 이벤트 span UUID만 `UuidWithoutHyphenConverter`로 하이픈 없는 32자 문자열에 저장한다.
- 상태가 변하는 이력 테이블은 `AuditableEntity`를 상속해 `created_at`/`updated_at`을 관리한다 (이벤트 로그처럼 자체 시각 컬럼을 가진 INSERT 위주 테이블은 제외).
- 모든 Caffeine 캐시에 `maximumSize`를 설정한다. 영구 결과(Markdown/PDF/DB)의 존재 여부는 메모리 `Map`이 아니라 저장소 조회 포트로 확인한다.

### 리포트 산출물

- Markdown 문자열을 직접 조립하지 않고 `reporting.markdown`의 객체 모델(`MarkdownContent`, `MarkdownPage`, `MarkdownTable` 등)을 사용한다. 이 패키지는 Spring/파일시스템/PDF에 의존하지 않는다.
- 산출물 기본 경로는 `reports/markdown`, `reports/pdf` (`reporting.markdown.storage-path`, `reporting.pdf.storage-path`). `/reports`는 gitignore 대상이다.

## 코드 컨벤션 요약

`docs/Convetion.md`가 정본이며, 자주 걸리는 항목은 다음과 같다.

- 직접 선언하는 모든 함수에 JavaDoc을 작성한다. 모듈 간 이벤트 클래스에는 송신/수신 서비스를 `{@code 모듈명 - 컴포넌트명}` 텍스트로 명시한다(다른 모듈에 `{@link}` 컴파일 의존성을 만들지 않는다).
- 함수는 주석·빈 줄 제외 최대 30줄, 조건문/반복문 깊이는 1 depth 이하, 직접 매개변수는 최대 2개(초과 시 Command/Request/Criteria 등 Parameter Object로 묶는다).
- `if` 조건의 논리 연산자가 3개 이상이면 조건별로 줄바꿈한다.
- 의존성 주입은 생성자 주입(`@RequiredArgsConstructor`)만 사용한다. 필드는 `private final`, 지역변수·파라미터에 `final`을 붙인다.
- 현재 시각은 `Instant.now()`가 아니라 주입된 `Clock`을 사용한다.
- 조건 분기가 늘어나는 지점은 기능 패키지 내부의 `strategy` 패키지에 전략 패턴으로 둔다 (`PortfolioReportStrategy`, `...StrategyRegistry`).
- 파일 끝은 마지막 코드 줄 직후 하나의 개행으로 끝낸다(닫는 중괄호 뒤 빈 줄 금지).
- 민감정보(토큰, Secret, 전체 계좌번호)는 로그에 남기지 않는다. `local`/`dev` 프로필에서 `MethodCallLoggingAspect`, `EventCallLoggingAspect`가 함수/이벤트 호출을 DEBUG로 추적하며 마스킹을 적용한다.

## 테스트 규칙

- TDD를 기본으로 하며 테스트 없는 기능은 완료로 보지 않는다 (`docs/test/0001-test-code-and-tdd-guide.md`).
- 테스트 함수명은 **한글**로 `[조건]하면 [결과]한다` 형태로 작성하고 `@DisplayName`은 최소로 쓴다. 본문은 `/* given */ /* when */ /* then */` 주석 구조를 지킨다.
- AssertJ를 기본 Assertion으로 사용한다. Mock은 외부 협력자에만 쓰고 불필요한 stubbing을 남기지 않는다.
- `@SpringBootTest`는 컨텍스트/Modulith 검증과 영속성 통합 테스트에만 사용한다. 대부분의 테스트는 순수 단위 테스트다.
- 테스트 클래스는 대상 클래스와 동일한 패키지에 `대상클래스명Test`로 둔다.

## 커밋 및 PR

- 커밋 메시지: `Type(#이슈번호): 한글 요약` (예: `Feat(#12): 이메일 발송 이력 저장 기능 구현`). Type은 `Feat`, `Fix`, `Refactor`, `Test`, `Docs`, `Chore`.
- 브랜치: `feat/#이슈번호`. PR 템플릿은 `.github/PULL_REQUEST_TEMPLATE.md`.
- 새 작업 브랜치의 첫 커밋은 즉시 푸시하고 Draft PR을 생성한다. 완료 시 PR 본문에 최종 변경 내용과 테스트 결과를 반영한다.

## 참고 문서

- `AGENTS.md`, `.ai/README.md`, `.ai/memory.md` — AI Agent 공용 규칙과 공유 메모리 (작업 전 필독)
- `docs/adr/` — 아키텍처 결정 기록 (0001 모듈형 헥사고날, 0002 모듈 통신·외부 연동, 0003 Port/Adapter 경계 및 명명 규칙, 0004 Persistence, 0005 EDA, 0006 Infrastructure 경계)
- `docs/Convetion.md` — 코드 컨벤션 정본
- `docs/event_process.md` — 이벤트 추적/재시도/로그 구조
- `docs/test/` — 테스트·TDD 가이드, JaCoCo 가이드
- 패키지별 `README.md` (`common/annotation`, `common/event`, `common/retry`, `common/time`, `reporting/markdown`)
