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
- [decision] 진행 중인 이슈의 TODO는 최신 상태로 관리하고, 작업 완료 즉시 제거한다. — @codex, 2026-08-15
- [decision] 이슈 #25(주문 실행 안전장치)는 #14/#15/#16/#17의 공용 부품이다. `OrderExecutionGuard`(실행 차단), `ClientOrderId`(멱등키), `TossOrderApiExecutor`(재시도 없는 주문 전용 실행기), `OrderHistoryPort`/`OrderHistoryPersistenceAdapter`(`TRAD.order_history`)를 그대로 재사용하고, 같은 구조를 다시 만들지 않는다. 상세는 `docs/order_safety.md`. — @claude, 2026-08-14
- [decision] 주문은 운영 환경에서만 실제 API를 호출한다. `local`·`dev`에서는 `@NonProductionProfile` 가드가 실제 호출을 생략하고 99% 성공 응답, 1% `ORDER_SIMULATION_FAILED`를 반환한다. — @codex, 2026-08-13
- [decision] 주문과 정정은 PK 공유 1:1 테이블로 분리하며, 정정 API의 ID는 토스증권 발급 식별자를 사용한다. — @codex, 2026-08-14
- [context] 전체 물리 FK 관계 ERD는 `docs/database_erd.md`, 테이블·컬럼·관계 명세는 `docs/database_schema.md`에서 관리하고 스키마 변경 시 함께 수정한다. — @codex, 2026-08-14
- [decision] 이슈 #16 주문 취소는 `TRAD.order_cancellation_history`를 주문과 PK 공유 1:1로 저장한다. 취소와 정정은 원주문 비관적 잠금 후 상대 작업의 진행 상태를 확인해 충돌을 차단한다. — @codex, 2026-08-15
- [context] 모든 HTTP API의 IntelliJ IDEA 실행 예시는 프로젝트 루트 `http-client/`에서 관리하며, 공통 비민감 값은 `http-client.env.json`의 `local` 환경에 둔다. — @codex, 2026-08-15
- [decision] 주식 주문은 `POST /api/v1/trading/orders`로 동기 접수한 뒤 `202 Accepted`를 반환한다. 이력은 실제 API 또는 모의 주문 전에 `READY`, 결과 수신 후 `SUCCESS`/`FAILED`로 갱신한다. — @codex, 2026-08-13
- [decision] 이슈 #30 계좌는 독립 `account` 모듈과 `ACCT` 스키마로 분리하고, `ManageAccountUseCase` → `ManageAccountService` → `AccountPort` → 영속 Adapter 헥사고날로 구성한다. — @codex, 2026-08-13
- [decision] 계좌는 증권사에 등록된 `BROKERAGE` 계좌와 그 계좌를 논리적으로 분리한 `VIRTUAL` 계좌로 구분한다. 가상 계좌는 실제 계좌만 참조하며 거래 내역에는 실제 계좌번호를 저장한다. — @codex, 2026-08-13
- [decision] 계좌번호는 최대 20자, 종목 심볼은 최대 6자로 제한하고 계좌 보유·거래 마켓은 enum으로 관리한다. — @codex, 2026-08-13
- [decision] 범용 계좌 `attributes`는 제거하고, 토스증권 계좌 일련번호는 `ACCT.toss_brokerage_account` 상세 테이블에 명시적으로 저장한다. 키움증권·한국투자증권 전용 필드는 요구사항이 확인될 때 추가한다. — @codex, 2026-08-13
- [decision] 주문 이력의 방향은 `OrderSide`, 주문 방식은 `OrderType` enum으로 관리하고, 종목은 `Symbol` 값 객체와 JPA `SymbolConverter`로 VARCHAR(6)에 저장한다. — @codex, 2026-08-13
- [decision] `AccountEntity.accountId`는 `ManageAccountCommand`에서 받지 않고 `AccountPersistenceAdapter`가 `UUID.randomUUID()`로 생성해 반환한다. `ManageAccountUseCase`의 register 계열 메서드는 `void`가 아닌 생성된 `UUID`를 반환한다. — @claude, 2026-08-14
- [decision] `AccountHoldingEntity`는 `(accountId, market, symbol)` 복합키를 `@EmbeddedId`로 관리한다. — @claude, 2026-08-14
- [decision] `Currency`(`common.currency`)는 account 모듈 전 엔티티·Command와 `trading.OrderHistoryEntity`/`RecordOrderHistoryCommand`까지 전역 적용했다(`@Enumerated(STRING)`, raw `String` 폐지). — @claude, 2026-08-14
- [decision] `ClientOrderId`는 증권사 코드(4), 시각(14), 밀리초(3), Base36 노드 ID(2), 시퀀스(4), SecureRandom 난수(9)의 36자로 생성하고 `OrderHistoryEntity`의 `@EmbeddedId`로 저장한다. — @codex, 2026-08-14
- [decision] 프로덕션 코드의 복합 분기는 `is`, `has`, `can`으로 시작하는 의미 중심 boolean 함수로 분리한다. 단순 null 확인·단일 비교와 테스트 코드는 예외다. — @codex, 2026-08-14
- [decision] Request, Response, Command, Result, Entity 등 객체 간 변환은 대상 객체가 Builder를 제공하면 생성자 직접 호출 대신 Builder를 사용한다. — @codex, 2026-08-15
- [decision] AI Agent는 사용자 재승인 없이 검증된 프로세스 단위로 커밋하고 푸시한다. 새 작업 브랜치의 첫 변경을 커밋하면 즉시 푸시하고 변경점과 진행 상태를 확인할 수 있는 Draft PR을 생성하며, 완료 후 최종 변경 내용과 테스트 결과로 PR 본문을 업데이트한다. 사용 가능 토큰이 5% 미만이면 `.ai/handoffs/YYYY-MM-DD-issue-N.md`에 진행 상황과 후속 명령을 기록하고 작업을 종료한다. — @codex, 2026-08-15
- [decision] GitHub Actions CI는 `main`·`feat/**` 푸시와 `main` 대상 PR에서 JDK 21로 `./gradlew --no-daemon test`를 실행하고, 실패 시 JaCoCo HTML 리포트를 업로드한다. — @codex, 2026-08-15
- [decision] 고객은 독립 `customer` 모듈과 `CUST` 스키마에서 이메일·증권사 인증정보·정기 작업 구독을 관리한다. `Customer`는 증권사와 정기 작업을 Map 연관관계로 소유하며, 증권사 등록은 별도 UUID를 PK로 사용하고 `clientId`·`clientSecret`을 저장한다. — @codex, 2026-08-15
- [decision] 이슈 #48 자동매매는 `trading` 모듈이 소유한다. 스케줄러는 시장별로 분리해 `KoreaAutoTradingScheduler`(Asia/Seoul), `UnitedStatesAutoTradingScheduler`(America/New_York)가 각각 자기 시장의 개장 여부를 확인한 뒤 `ExecuteAutoTradingUseCase`를 호출한다. `AutoTradingService`는 `accountId`로 계좌를 조회해 증권사·계좌번호·계좌 일련번호를 얻고, 대상 시장에 속한 보유 종목마다 토스증권 실시간 시세와 거시경제 요약을 모아 AI Agent에게 BUY/SELL/HOLD 한 단어 판단을 받은 뒤 MARKET 주문을 낸다. BUY 수량은 `현금 매수 가능 금액 × buy-ratio ÷ 현재가`(내림), SELL은 보유 전량이며 잔액은 종목마다 재조회한다. — @claude, 2026-08-23
- [decision] 자동매매 설정은 `trading.auto-trading.*`(`account-id`, `buy-ratio`, `provider`, `prompt-location`, `korea.{enabled,cron,zone}`, `united-states.{enabled,cron,zone}`)로 관리한다. 시장별 `enabled` 기본값은 false, 기본 cron은 월~금 5분 주기다. 매매 판단 프롬프트는 `prompt-location`이 가리키는 외부 파일을 매 호출마다 다시 읽어 무중단 교체가 가능하며, 기본값은 `classpath:prompts/trading-advice.md`다. — @claude, 2026-08-23
- [decision] `account` 모듈의 `application.port.in`, `application.result`, `domain.type` 패키지에 `@NamedInterface("api")` package-info를 추가해 공개했다. `AccountResult`는 토스증권 계좌에만 존재하는 `accountSequence`를 함께 노출해, 다른 모듈이 계좌 식별자 하나로 증권사·계좌번호·계좌 일련번호를 해석할 수 있다. — @claude, 2026-08-23
- [decision] `agent`·`analysis` 모듈의 `application.port.in`, `application.command`, `application.result`, `domain.type` 패키지에 `@NamedInterface("api")` package-info를 추가해 다른 모듈에 공개했다. `trading`이 이 두 모듈의 UseCase를 Out Adapter에서 호출한다. — @claude, 2026-08-22
- [decision] 로컬 PostgreSQL 컨테이너는 루트 `run-postgresql.sh`로 실행하며 기본 컨테이너/볼륨은 `tomas-postgresql`/`tomas-postgresql-data`, 접속값은 `POSTGRES_*` 환경변수로 재정의한다. — @codex, 2026-08-23
- [decision] Docker Compose dev 실행은 루트 `run-docker-compose.sh`를 사용한다. `.env.dev`가 없으면 필수 Toss·메일 값을 입력받아 생성하고, 있으면 내용을 출력한 뒤 기존 파일 사용·새로 생성·종료 중 선택한다. `.env*`는 Git에서 제외한다. — @codex, 2026-08-23
- [decision] 실행 환경은 local=H2 embedded, dev=Docker Compose PostgreSQL, prod=EC2와 AWS RDS PostgreSQL로 분리한다. datasource와 비밀 환경변수는 각 profile 설정에서 관리하며 prod는 datasource, DB 암호화 키, Toss, SMTP 값을 필수로 주입한다. H2와 PostgreSQL의 Hibernate 검증 호환을 위해 문자열 식별자는 `VARCHAR`, 장문은 `TEXT`로 정의한다. — @codex, 2026-08-23
- [decision] `application.yml`에는 환경에 무관한 서비스·외부 API 기본값만 두고, 루트 `application-local|dev|prod.yml`은 각 환경 폴더의 `application-{profile}-{domain}.yml`을 import한다. datasource·SMTP·Toss 인증·DB 암호화 키는 `resources/local|dev|prod/`에서 환경·분류별로 관리한다. — @codex, 2026-08-23

- [decision] `adapter.in`의 모든 진입 함수는 `@EventTracked`를 선언해 이벤트 로그를 남긴다. Controller·Scheduler는 `ORIGINAL`, 이벤트 리스너는 `NEXT`/`CURRENT`, Application Service는 `REQUIRED`를 사용한다. 이에 맞춰 `EventServiceCode`에 `ACCOUNT(ACCT)`, `AGENT(AGNT)`, `CUSTOMER(CUST)`를 추가하고 기존 `ORIGINAL` Service(리포트 생성, 주문 접수·정정·취소)를 `REQUIRED`로 변경했다. — @claude, 2026-08-23
- [decision] Spring Shell UI는 공식 JLine/JANSI 스타터를 사용하고 `tomas ❯` 색상 프롬프트, 브랜드 배너, 자동완성·히스토리 검색을 제공한다. — @codex, 2026-08-23
- [decision] local·dev 시작 시 DB의 Toss 인증정보, 자동매매 LLM 선택, 선택한 LLM 설정을 검사하고 누락 값은 Shell 초기 설정에서 입력받아 Customer에 암호화 저장한다. 자동매매 UseCase도 증권사 인증정보가 없으면 외부 조회 전에 중단한다. — @codex, 2026-08-23
- [decision] local·dev Shell 시작 시 EMAIL, Toss 증권사 토큰, LLM 등록 여부와 미등록 항목의 등록 명령만 출력하며 시작 과정에서 대화형 입력을 강제하지 않는다. — @codex, 2026-08-23
- [decision] Shell 상태 출력은 `common.shell.ShellPanel` 하나로 통일한다. 제목·구획·이름/값 행을 받아 JLine `AttributedString.columnLength()`로 한글 폭을 계산해 정렬하고 `toAnsi(terminal)`로 렌더링하므로 색상·박스 문자를 지원하지 않는 터미널에서는 자동으로 제거된다. 등록 여부는 초록/노랑 텍스트로만 표시하고 `●`·`✔` 같은 East Asian Ambiguous 폭 문자는 쓰지 않는다(CJK 터미널에서 폭이 2로 렌더링되어 정렬이 깨진다). `status` 명령과 시작 환영 패널이 이 클래스를 함께 사용한다. — @claude, 2026-08-24
- [decision] 모든 Spring Shell 명령 결과는 기존 `ShellOutput`에서 직렬화한 뒤 `ShellPanel`의 `실행 결과` 패널로 출력한다. 명령별 출력 UI를 추가하지 않고 공통 출력 경로 하나만 유지한다. — @codex, 2026-08-24
- [decision] Spring Shell은 기동 시 생성하거나 최근 조회한 고객 ID를 `ShellCustomerContext`에 활성 고객으로 보관한다. `customer use`로 전환하며 고객 조회·증권사·LLM·자동매매·정기 작업 Shell 명령과 `status`는 최신 고객을 재조회하지 않고 활성 고객 ID를 사용한다. 컨텍스트는 JVM 실행 동안만 유지하고 Application Service나 비동기 작업으로 전파하지 않는다. — @codex, 2026-08-24
- [gotcha] JLine 터미널 출력을 검증하는 테스트는 `TerminalBuilder.dumb(true)`를 쓰면 환경에 따라 PTY 터미널이 잡혀 출력이 캡처되지 않는다. `new DumbTerminal("test", "dumb", in, out, UTF_8)`로 직접 생성한다. — @claude, 2026-08-24

## 진행 중 / TODO
<!-- 예: - [todo] 이메일 도메인 검증 정책 문서화 (#12) — @codex, 2026-08-13 -->
- [todo] 자동매매(#48)는 신규 매수·매도만 실행한다. 주문 정정·취소 자동 실행은 미구현이며 필요 시 별도 이슈로 진행한다. — @claude, 2026-08-23

## Gotcha (재발 방지)
<!-- 예: - [gotcha] H2 인메모리라 재기동 시 미완료 이벤트 유실, 리스너는 멱등. — @claude, 2026-08-13 -->
- [gotcha] Hibernate 7.4는 H2에서 `EnumType.STRING`을 native `ENUM` JDBC 타입으로 바인딩할 수 있다. `VARCHAR` 컬럼의 CHECK 제약과 함께 쓰는 enum 필드는 `@JdbcTypeCode(SqlTypes.VARCHAR)`로 명시해 문자열로 바인딩한다. — @codex, 2026-08-23
- [gotcha] Hibernate는 `@Id` 필드에 `AttributeConverter`(`@Convert`)를 금지한다("'AttributeConverter' not allowed for attribute ... annotated '@jakarta.persistence.Id'", `ApplicationContext` 로딩 자체가 실패). 값 객체를 PK로 쓰려면 엔티티 필드는 raw 타입(`String` 등)으로 두고 Adapter 경계에서 변환한다(`AccountEntity.accountId` 패턴 참고). — @claude, 2026-08-14
- [decision] 이슈 #24 매도 가능 수량(`GET /api/v1/sellable-quantity`)·수수료(`GET /api/v1/commissions`) 조회는 토스증권 공식 OpenAPI 문서(`https://openapi.tossinvest.com/openapi-docs/latest/openapi.json`)의 실제 스키마를 확인해 구현했다. `sellable-quantity`는 계좌 헤더+`symbol` 쿼리로 종목별 수량 문자열을, `commissions`는 계좌 헤더만으로 시장별 수수료 배열(`marketCountry`, `commissionRate`, `startDate`, `endDate`)을 반환한다. 이슈 범위가 Out Port·Client·Adapter까지였으므로 In Port/Controller는 만들지 않았고, 주문 흐름(#14~#17)에서 Port를 직접 소비한다. — @claude, 2026-08-15
- [decision] 이슈 #22 토스증권 환율(`GET /api/v1/exchange-rate`)은 `docs/adr/0007`에 따라 `exchange` 모듈(Naver)과 통합하지 않고 `trading` 모듈 안에 `BrokerExchangeRatePort`/`TossExchangeRateAdapter`/`TossExchangeRateClient`로 자체 보유한다. 근거: 토스 인증·재시도·오류 변환 인프라가 `trading` 내부 전용이라 `exchange`가 이를 쓰려면 모듈 경계(ADR-0002)를 위반하거나 중복 구현해야 함, `TradingErrorCode`에 `EXCHANGE_RATE_NOT_FOUND`/`UNSUPPORTED_CURRENCY`가 이미 정의돼 있어 애초에 `trading` 소유로 설계돼 있었음, 증권사 계산용 환율과 리포트 표시용 환율은 용도가 달라 폴백이 실효성 없음. `TossErrorTranslator`에 `exchange-rate-not-found→EXCHANGE_RATE_NOT_FOUND`, `invalid-request→UNSUPPORTED_CURRENCY` 매핑을 추가했다. `exchange` 모듈은 변경하지 않았다. — @claude, 2026-08-15
- [decision] DB 개인정보 필드(계좌번호, 이메일, 주문 ID, 클라이언트 시크릿 등)는 `common.persistence.DatabaseEncryption` + JPA `AttributeConverter`(`EncryptedStringConverter`, `SearchableEncryptedStringConverter`)로 자동 암복호화한다. 검색·유니크 제약이 필요한 필드는 `SearchableEncryptedStringConverter`(결정적 암호화)를, 그 외는 `EncryptedStringConverter`(비결정적)를 사용한다. 키는 `DATABASE_ENCRYPTION_KEY` 환경변수/`database.encryption-key` 프로퍼티로 주입하며 Base64 32바이트여야 한다. `local`/`dev` 프로필은 기본 키를 제공하고, 프로덕션(`application.yml`)은 기본값 없이 명시적 설정을 강제한다. — @claude, 2026-08-16
- [decision] 이슈 #42 로컬 실행은 루트 `run.sh`로 통일한다. 인자로 `local|dev|prod` 프로필을 받고(기본값 `local`) `SPRING_PROFILES_ACTIVE`를 지정해 `./gradlew bootRun`을 실행하며, JDK 21 설치 여부를 사전 점검한다. Docker 실행(#38)과는 별개 경로다. — @claude, 2026-08-16
- [decision] 이슈 #38 Docker 이미지는 멀티스테이지(`eclipse-temurin:21-jdk` 빌드 → `eclipse-temurin:21-jre` 런타임, non-root 유저)로 구성한다. 런타임 환경변수는 하드코딩하지 않고 `docker run -e`/오케스트레이터 주입에 위임한다. H2 인메모리라 로컬 실행에 필수 부가 서비스가 없어 `docker-compose.yml`은 이번 범위에서 제외했다. — @claude, 2026-08-16
- [decision] 암호화 구현은 직접 만든 `javax.crypto`(AES-GCM) 코드 대신 검증된 라이브러리 Jasypt(`org.jasypt:jasypt:1.9.3`, `PBEWITHHMACSHA512ANDAES_256`)로 교체했다(사용자가 기존 방식을 이해하기 어렵다고 요청). `encrypt`는 매번 랜덤 IV/salt, `encryptDeterministic`은 고정 IV/salt(내부 `FixedIvGenerator`/`FixedSaltGenerator`, `includePlainIv/SaltInEncryptionResults=true`로 암호문에 값을 포함시켜 범용 `decrypt()` 하나로 두 방식 모두 복호화 가능)를 사용한다. `configure`/`encrypt`/`encryptDeterministic`/`decrypt` API는 그대로 유지해 Converter·Config는 변경하지 않았다. — @claude, 2026-08-16
- [decision] `common.persistence.ObjectId`(UUID 대용, `SSSS-CCCC-yyyyMMddHHmmss-랜덤11자리`)는 값 객체(record)로, 생성 로직은 `ObjectIdGenerator`(`@Component`, `EventIdGenerator`와 동일하게 `Clock` 생성자 주입)로 분리했다. `@UtilityClass` static 방식은 `Clock` 주입 규칙(CLAUDE.md)과 충돌해 폐기. `TimestampMode.HIDDEN` 타임스탬프 마스킹은 SHA-256 대신 FNV-1a 64bit 해시를 쓴다(체크 예외 `NoSuchAlgorithmException`의 catch 블록이 항상 도달 불가능해 JaCoCo 100% 라인 커버리지를 만족시킬 수 없었음; 이 마스킹은 암호학적 보안이 아니라 타임스탬프 은닉 목적이라 대체 가능하다고 판단). — @claude, 2026-08-16
- [decision] `EventId`(`orgEventId`/`trzEventId`)에 내장된 32자 UUID를 `ObjectId`로 교체했다. `EventIdGenerator`는 `objectIdGenerator.generate(serviceCode, "TRAC", HIDDEN)`으로 ObjectId를 생성해 삽입하므로 최종 문자열은 `타임스탬프16 + 서비스코드4 + ObjectId36(서비스코드-TRAC-타임스탬프14-랜덤11) + 순번2` 형태다. eventlog/email/trading의 관련 Entity·Command·`schema.sql`의 `org_event_id`/`trz_event_id` 컬럼을 CHAR(32)에서 CHAR(36)으로 넓혔다. `ObjectIdConverter`는 하이픈을 제거하지 않고 그대로 저장하므로(구 `UuidWithoutHyphenConverter`와 다름) DB 컬럼 원시값을 검증하는 테스트는 하이픈 포함 36자 문자열을 써야 한다. `spanId`/`parentSpanId`, `EmailDeliveryResult.deliveryId`, `account_id`/`customer_id`/`transaction_id`/`brokerage_account_id` 등 독립 생성 UUID는 이번 범위에서 제외했다. — @claude, 2026-08-17
- [decision] Account/Customer PK를 UUID에서 ObjectId로 전환. 서비스/카테고리 코드는 ACCT-ACNT(실제 계좌), ACCT-VACT(가상 계좌), CUST-CSTM(고객)이며 TimestampMode.VISIBLE로 생성해 PK가 시간순 정렬되도록 한다. Entity의 @Id/@EmbeddedId는 여전히 String이고 Adapter 경계에서 ObjectId.value()로 변환한다(Hibernate가 @Id에 AttributeConverter를 허용하지 않음). eventlog span_id는 CHAR(32) UUID 유지. — @claude, 2026-08-17
- [decision] 이슈 #49 고객/계좌 조회 API. `ACCT.account`에 `customer_id` FK가 없어 고객→계좌 하위 목록 조회는 이번 범위에서 제외하고, `GET /api/v1/customers/{customerId}`·`GET /api/v1/accounts/{accountId}`로 각 모듈을 ID 기준 독립 리소스로 조회한다. 계좌 조회는 실제(`AccountEntity`)/가상(`VirtualAccountEntity`) 계좌가 별도 테이블이라 `recordTransaction()`과 동일하게 두 리포지토리를 `.or()`로 폴백 조회한다. 보유종목은 계좌와 JPA 연관관계가 없어 `AccountHoldingJpaRepository.findByIdAccountId`로 별도 조회한다. 기존 `@NonProductionProfile` 컨트롤러 컨벤션을 따르고, Controller/Response/Result는 JaCoCo 제외 대상이라 기존 `@SpringBootTest` 영속성 통합 테스트(UseCase 오토와이어링)에 케이스만 추가했다. — @claude, 2026-08-17
- [decision] 이슈 #49 고객 수정 API는 기존 `ManageCustomerUseCase`의 `registerBroker`(업서트)·`changeScheduledJobSubscription`을 각각 `PUT /api/v1/customers/{customerId}/brokers`, `PATCH /api/v1/customers/{customerId}/scheduled-jobs/{jobType}`로 노출했다. 계좌 모듈은 필드 수정 도메인 로직 자체가 없어(등록/보유종목·거래 기록만 존재) 새 수정 개념을 만들지 않고 API를 추가하지 않았다. — @claude, 2026-08-17
- [decision] 이슈 #63 범용 AI Agent 실행 엔진(`agent` 모듈, `AGNT` 스키마)을 신설했다. LLM 프로바이더는 아직 미정이라 `LlmPort` 인터페이스만 두고 `StubLlmAdapter`가 고정 응답을 반환한다. MVP 범위는 세션 기반 대화 이력 유지(`agent_session`/`agent_message`)까지이며 도구 호출(tool use)은 범위 밖이다. 메시지는 update가 없는 INSERT 전용 이력이라 `AuditableEntity` 대신 자체 `@CreationTimestamp(source=SourceType.DB)` 필드만 두었고, `AgentPersistenceAdapter.saveMessage`는 DB 생성 `created_at`을 즉시 반영하기 위해 `saveAndFlush`를 사용한다. — @claude, 2026-08-17
- [decision] 이슈 #65 `StubLlmAdapter`를 OpenAI/Claude/Gemini 실 연동으로 대체했다. LLM 프로바이더는 세션 고정이 아니라 `SendMessage.provider` 필드로 요청마다 선택하며, `LlmProviderRegistry`가 provider→`LlmPort` 맵에서 조회한다. 오류 변환은 1차로 HTTP 상태코드 기준 공용 처리(`LlmErrorTranslator`)만 두었고 프로바이더별 응답 본문 파싱은 범위 밖이다. 각 프로바이더 어댑터는 `@ConditionalOnExpression("!'${agent.llm.<provider>.api-key:}'.isBlank()")`로 API 키가 설정된 경우에만 빈 등록되도록 했다 — 운영에서 미설정 프로바이더를 아예 안 띄우는 효과와, 테스트/CI(키 미설정)에서 실제 어댑터가 등록되지 않아 `@TestConfiguration` stub과 provider 키가 충돌하지 않는 효과를 동시에 얻는다. 외부 연동 어댑터를 프로필 없이 테스트에서 격리해야 할 때 재사용할 수 있는 패턴이다. — @claude, 2026-08-18
- [decision] 이슈 #55 `email` 모듈을 `notification` 모듈로, `EMAL` 스키마·오류코드 접두사를 `NOTI`로 변경했다(`EventServiceCode.NOTIFICATION`). 채널 확장은 채널별 패키지 분리로만 대비한다: 도메인은 `notification.domain.<채널>`, Out Adapter는 `notification.adapter.out.channel.<채널>`, 이력 테이블은 `NOTI.<채널>_delivery_history`를 형제로 추가한다. 채널마다 수신자 정보와 이력 항목이 달라 단일 이력 테이블로 합치지 않으며, 구현체가 하나인 시점에 `NotificationChannel` enum이나 채널 디스패처는 만들지 않는다(채널이 둘 이상 될 때 도입). SMTP 설정 키는 `notification.email.*`이고 환경변수 `MAIL_*`는 그대로다. — @claude, 2026-08-21
- [gotcha] `waitForTasksToCompleteOnShutdown(true)` 실행기는 Spring이 컨텍스트 종료 이벤트가 아닌 Bean 파괴 단계에서 종료하므로 DataSource보다 늦게 닫힐 수 있다. eventLogTaskExecutor는 `ContextClosedEvent` 리스너에서 `shutdown()`을 호출해 큐를 먼저 비운다. 비동기 로그 저장 실패는 `AsyncUncaughtExceptionHandler`로 경고 한 줄만 남긴다. — @claude, 2026-08-23
- [decision] 첫 Shell 기동 시 `CUST.customer`가 없으면 닉네임과 이메일을 필수 입력받아 기본 고객을 생성하고, 이후 기동에는 저장된 닉네임으로 설정 상태 환영 패널을 출력한다. 증권사/LLM 비밀 설정은 기존 Shell 명령으로 등록한다. — @codex, 2026-08-23
- [decision] 고객의 증권사 인증정보 등록 후 `BrokerCredentialRegisteredEvent`를 동기 발행하며, Trading 리스너가 토스 계좌를 조회해 Account에 저장한다. `registerTossBrokerage`는 `(customer_id, broker, account_number)` 기존 행을 반환해 재등록을 멱등 처리한다. — @codex, 2026-08-23
- [decision] 모든 Spring Shell 명령은 명령어 실행 후 `ComponentFlow`로 값을 순차 입력받으며, enum·증권사·LLM 선택은 방향키와 Enter를 사용하는 단일 선택 UI로 제공한다. 미지원 증권사는 준비중으로 표시하고 선택을 비활성화한다. — @codex, 2026-08-23
- [gotcha] Gradle `bootRun`은 자식 JVM에 실제 TTY를 전달하지 않고 기본 `screen` 인코딩은 박스 문자를 깨뜨린다. `./run.sh local`은 `xterm-256color` `screen` 세션을 시작해 `Started TomasApplication` 로그를 확인하고 `build/tomas.log`를 남기며, `./run.sh shell`로 접속하고 `stop.sh`로 종료한다. — @codex, 2026-08-27
- [decision] Spring Shell의 `exit`는 현재 `screen` 접속만 분리하며, `stop.sh`는 `lsof`로 서버 포트(기본 8080)의 PID를 확인해 `kill -9`로 전체 애플리케이션을 종료하고 실행 내용을 출력한다. — @codex, 2026-08-27
- [decision] `BrokerCredentialRegisteredEvent`의 `AFTER_COMMIT` 계좌 동기화는 종료된 원 트랜잭션에 참여하지 않도록 이벤트 리스너에서 `REQUIRES_NEW` 트랜잭션으로 처리한다. — @codex, 2026-08-23
- [decision] 실제 증권사 계좌는 `ACCT.account.customer_id`로 소유 고객을 저장하며, Shell의 `account find`는 활성 고객의 실제 계좌를 `증권사 / 계좌번호 / 계좌명`으로 표시하고 하위 가상계좌를 `1.1` 형식의 트리로 함께 표시해 상세 조회한다. 고객·에이전트 세션 선택도 ObjectId 직접 입력 대신 선택 UI를 사용한다. — @codex, 2026-08-25
- [decision] 이슈 #88 실제 증권사 계좌는 OPEN API 동기화로만 생성한다. Shell의 `account register`, `account update`, `account delete`는 활성 고객의 실제 계좌 하위 가상계좌만 생성·수정·제거하며, 제거 시 해당 가상계좌의 보유·거래 이력만 정리한다. — @codex, 2026-08-25
- [decision] 이슈 #88 OPEN API 계좌 동기화는 원화 매수 가능 금액을 실제 계좌 잔액으로 저장하고 재동기화 시 갱신한다. 가상계좌는 `01 - 기본 계좌` 종류를 선택해 0원으로 생성하며, 잔액은 같은 실제 계좌 계층 안의 `account transfer`로만 이동한다. — @codex, 2026-08-25
- [decision] 이슈 #86 Shell 화면은 JLine `Status`로 하단 한 줄을 예약해 입력 프롬프트를 출력 스크롤 영역과 분리하고, 입력 영역 아래에 활성 고객 닉네임을 `현재 사용자`로 표시한다. Status 미지원 터미널은 기존 출력 방식으로 동작한다. — @codex, 2026-08-24
- [gotcha] Spring Shell 기본 `clear`는 커서를 화면 상단으로 이동하므로 비활성화한다. TOMAS `clear`는 JLine `Status`를 한 번만 reset한 뒤 상태바를 다시 그리고 입력 커서를 상태바 바로 위 하단으로 이동한다. 일반 프롬프트 갱신에서는 reset하지 않아 구분선과 사용자 정보가 누적되지 않게 한다. — @codex, 2026-08-24
- [decision] 구현 또는 운영 합의가 끝나지 않은 제안 문서는 `docs/draft/`에서 관리하고, 확정되면 ADR 또는 정식 문서로 이동한 뒤 draft를 삭제한다. — @codex, 2026-08-23
