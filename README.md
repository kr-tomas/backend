# TOMAS

> Trading Operations & Market Analytics System

TOMAS는 증권사 API와 LLM을 결합해 시장 데이터 조회, 계좌·주문 관리, 자동매매 판단, 투자 리포트 생성과 이메일 발송을 수행하는 개인용 투자 운영 시스템입니다.

Spring Boot 애플리케이션 한 프로세스 안에서 업무를 모듈로 분리한 **Spring Modulith 기반 모듈러 모놀리스**이며, 로컬·개발 환경에서는 같은 UseCase를 REST API와 Spring Shell로 실행할 수 있습니다.

> 투자 판단과 주문 결과에 대한 책임은 사용자에게 있습니다. 실제 주문은 기본적으로 비활성화되어 있습니다.

## 주요 기능

- **증권 계좌**: 토스증권 계좌, 잔액, 보유 종목, 매수 가능 금액 조회
- **시장 데이터**: 국내·미국 시장 일정, 현재가, 캔들, 체결, 호가, 가격 제한 조회
- **종목 정보**: 종목 기본 정보, 전체 종목, 투자 유의 정보 조회
- **주문 관리**: 주문 접수, 조회, 정정, 취소와 처리 이력 저장
- **자동매매**: 고객별 계좌와 LLM 설정을 사용한 한국·미국 시장 스케줄 실행
- **시장 분석**: CNN Fear & Greed Index, New York Fed 기준금리 조회
- **환율**: 네이버 환율 조회와 포트폴리오 리포트 환산
- **AI Agent**: OpenAI, Claude, Gemini 중 요청별 프로바이더를 선택하는 세션 기반 대화
- **리포트**: Markdown 문서, PDF, 포트폴리오·거시경제 리포트 생성
- **알림**: SMTP 이메일 발송과 발송 이력 저장
- **고객 설정**: 증권사 인증정보, LLM API 설정, 자동매매 LLM, 정기 리포트 구독 관리
- **관측성**: 이벤트·메서드 실행 추적, 오류 이력, 재시도 횟수와 처리 시간 저장

## 기술 스택

| 구분 | 기술 |
| --- | --- |
| Language | Java 21 |
| Framework | Spring Boot 4.1, Spring Framework 7 |
| Architecture | Spring Modulith 2.1, Hexagonal Architecture, Event-Driven Architecture |
| Interface | Spring Shell 4, Spring MVC REST API |
| Persistence | Spring Data JPA, Hibernate, H2, PostgreSQL 17 |
| Cache | Caffeine |
| Document | CommonMark, OpenHTMLToPDF, Apache PDFBox |
| Notification | Spring Mail |
| Build / Test | Gradle, JUnit 5, AssertJ, JaCoCo |

## 빠른 시작

### 요구 사항

- JDK 21 이상
- macOS 또는 Linux 터미널
- 외부 연동 기능 사용 시 인터넷 연결
- PostgreSQL 또는 Docker는 `dev`·`prod` 프로필에서만 필요

### 로컬 실행

가장 간단한 실행 방법은 H2 인메모리 DB를 사용하는 `local` 프로필입니다.

```bash
./run.sh local
./run.sh -b local
./run.sh shell
./stop.sh
```

`./run.sh local`은 현재 터미널에서 실행하고, `./run.sh -b local`은 UTF-8 `screen` 세션에서 백그라운드로 실행합니다. 백그라운드 실행은 `./run.sh shell`로 접속하고 `exit` 또는 `Ctrl+A`, `D`로 현재 접속만 분리합니다. `./stop.sh`는 저장된 PID의 실제 리스닝 포트를 `lsof`로 출력한 뒤 종료하며, 기동 실패 로그는 `build/tomas.log`를 사용합니다.

첫 실행 시 닉네임과 이메일을 입력해 기본 고객을 생성합니다. 이후 필요한 외부 설정을 Shell에서 등록합니다.

```text
tomas ❯ customer broker-register
tomas ❯ customer llm-register
tomas ❯ customer auto-trading-llm
tomas ❯ help
```

등록한 증권사 Client ID·Secret과 LLM API Key는 DB에 암호화해 저장하며 로그에 원문을 남기지 않습니다.

### 개발용 PostgreSQL 실행

```bash
./run-postgresql.sh

SPRING_DATASOURCE_USERNAME=tomas \
SPRING_DATASOURCE_PASSWORD=tomas \
DATABASE_ENCRYPTION_KEY='<base64-encoded-256-bit-key>' \
./run.sh dev
```

기본 PostgreSQL 접속 정보는 `localhost:5432`, DB·사용자·비밀번호는 `tomas`입니다. `POSTGRES_PORT`, `POSTGRES_DB`, `POSTGRES_USER`, `POSTGRES_PASSWORD`로 변경할 수 있습니다.

### Docker Compose 실행

```bash
./run-docker-compose.sh
```

Docker Compose는 PostgreSQL과 TOMAS를 함께 실행하고 애플리케이션을 `8080` 포트에 노출합니다. 포트는 `TOMAS_PORT`로 변경할 수 있습니다.

## Spring Shell

Shell 명령은 명령어를 실행한 뒤 필요한 값을 대화형으로 입력받습니다. enum, 증권사, LLM 선택은 방향키와 `Enter`를 사용하고 API Key와 Secret은 화면에 표시하지 않습니다.

```text
status

analysis fear-greed
analysis reference-rates
exchange rate

customer register
customer find
customer broker-register
customer llm-register
customer auto-trading-llm
customer scheduled-job

account find
agent start
agent send
agent find

trading accounts
trading balance
trading holdings
trading markets
trading market
trading prices
trading candles
trading trades
trading orderbook
trading price-limits
trading stocks
trading stocks-all
trading warnings
trading orders
trading order
trading order-place
trading order-amend
trading order-cancel

report macroeconomic
report portfolio
report markdown
report pdf
report email
email send
```

전체 설명과 입력 예시는 [`docs/spring_shell.md`](docs/spring_shell.md)를 참고합니다.

## REST API

REST Controller는 `local`, `dev` 프로필에서만 활성화됩니다. IntelliJ IDEA HTTP Client 실행 예시는 [`http-client/README.md`](http-client/README.md)에 있습니다.

| 영역 | Method | Endpoint | 기능 |
| --- | --- | --- | --- |
| Account | `GET` | `/api/v1/accounts/{accountId}` | 등록 계좌·가상 계좌·보유 종목 조회 |
| Agent | `POST` | `/api/v1/agent/sessions` | 대화 세션 생성 |
| Agent | `POST` | `/api/v1/agent/sessions/{sessionId}/messages` | LLM 메시지 전송 |
| Agent | `GET` | `/api/v1/agent/sessions/{sessionId}` | 대화 이력 조회 |
| Analysis | `GET` | `/api/v1/analysis/fear-and-greed-index` | 공포·탐욕 지수 조회 |
| Analysis | `GET` | `/api/v1/analysis/reference-rates` | 미국 기준금리 조회 |
| Customer | `GET` | `/api/v1/customers/{customerId}` | 고객 설정 조회 |
| Customer | `PUT` | `/api/v1/customers/{customerId}/brokers` | 증권사 인증정보 등록 |
| Customer | `PATCH` | `/api/v1/customers/{customerId}/scheduled-jobs/{jobType}` | 정기 작업 구독 변경 |
| Exchange | `GET` | `/api/v1/exchange-rates` | 환율·환산 금액 조회 |
| Notification | `POST` | `/api/v1/emails` | 이메일 발송 |
| Reporting | `POST` | `/api/v1/reporting/macroeconomic-reports` | 거시경제 리포트 생성 요청 |
| Reporting | `POST` | `/api/v1/reporting/portfolio-reports` | 포트폴리오 리포트 생성 요청 |
| Reporting | `POST` | `/api/v1/reporting/markdown-documents` | Markdown 문서 저장 |
| Reporting | `POST` | `/api/v1/reporting/pdf-documents` | Markdown PDF 변환 |
| Reporting | `POST` | `/api/v1/reports/{reportId}/email` | 리포트 이메일 발송 요청 |
| Trading | `GET` | `/api/v1/account` | 증권사 계좌 목록 조회 |
| Trading | `GET` | `/api/v1/account/balance` | 매수 가능 금액 조회 |
| Trading | `GET` | `/api/v1/account/holdings` | 보유 종목 조회 |
| Trading | `GET` | `/api/v1/trading/markets` | 시장 일정 목록 조회 |
| Trading | `GET` | `/api/v1/trading/markets/{marketCode}` | 시장 일정 조회 |
| Trading | `GET` | `/api/v1/trading/market-data/prices` | 현재가 조회 |
| Trading | `GET` | `/api/v1/trading/market-data/candles/{symbol}` | 캔들 조회 |
| Trading | `GET` | `/api/v1/trading/market-data/trades/{symbol}` | 최근 체결 조회 |
| Trading | `GET` | `/api/v1/trading/market-data/orderbook/{symbol}` | 호가 조회 |
| Trading | `GET` | `/api/v1/trading/market-data/price-limits/{symbol}` | 가격 제한 조회 |
| Trading | `GET` | `/api/v1/trading/stocks` | 종목 기본 정보 조회 |
| Trading | `GET` | `/api/v1/trading/stocks/all` | 전체 종목 조회 |
| Trading | `GET` | `/api/v1/trading/stocks/{symbol}/warnings` | 투자 유의 정보 조회 |
| Trading | `GET` | `/api/v1/trading/orders` | 주문 목록 조회 |
| Trading | `GET` | `/api/v1/trading/orders/{orderId}` | 주문 상세 조회 |
| Trading | `POST` | `/api/v1/trading/orders` | 주문 접수 |
| Trading | `POST` | `/api/v1/trading/orders/{orderId}/amendments` | 주문 정정 |
| Trading | `POST` | `/api/v1/trading/orders/{orderId}/cancellations` | 주문 취소 |

리포트 생성, 리포트 이메일, 주문·정정·취소처럼 후속 처리가 필요한 요청은 식별자를 포함한 `202 Accepted` 응답을 사용할 수 있습니다.

## 주문 안전장치

- `broker.order.enabled` 기본값은 `false`입니다.
- `local`, `dev` 프로필은 실제 주문을 호출하지 않고 모의 주문 결과를 반환합니다.
- 운영 주문은 프로필, 주문 활성화 설정, 멱등 식별자 검증을 모두 통과해야 합니다.
- 주문은 `READY` 상태로 먼저 저장한 뒤 결과에 따라 `SUCCESS` 또는 `FAILED`로 갱신합니다.
- 정정과 취소는 원주문을 잠그고 서로 충돌하는 진행 상태를 차단합니다.
- 주문 API는 자동 재시도하지 않습니다.

상세 정책은 [`docs/order_safety.md`](docs/order_safety.md)를 참고합니다.

## 자동 실행

| 작업 | 기본 일정 | 기본 상태 |
| --- | --- | --- |
| 거시경제 리포트 | 매일 08:00, `Asia/Seoul` | 구독 고객이 있을 때 실행 |
| 한국 시장 자동매매 | 평일 5분 간격, `Asia/Seoul` | 비활성화 |
| 미국 시장 자동매매 | 평일 5분 간격, `America/New_York` | 비활성화 |

`local` 프로필은 개발 편의를 위해 한국 시장 자동매매가 활성화되어 있으므로, 실행 전에 `AUTO_TRADING_KR_ENABLED=false` 설정을 권장합니다.

자동매매는 고객에게 등록된 계좌와 선택된 LLM 설정이 모두 있어야 실행되며, 휴장 또는 장 운영 시간 외에는 주문하지 않습니다.

## 아키텍처

```text
adapter.in(api, shell, scheduler, event)
    → application.port.in
        → application.service
            → domain
            → application.port.out
                ← adapter.out(broker, llm, persistence, cache, smtp, file)
```

모듈 간에는 다른 모듈의 Domain, Service, Repository, Client를 직접 참조하지 않습니다. 외부 공개 지점은 다음 패키지로 제한합니다.

- `application.port.in`
- `application.command`
- `application.result`
- `event`

후속 처리는 `ReliableEventPublisher`가 발행하는 이벤트로 연결하며, `TomasApplicationTests`가 Spring Modulith 경계를 검증합니다.

### 애플리케이션 모듈

| 모듈 | 책임 |
| --- | --- |
| `account` | 실제·가상 계좌, 보유 종목과 거래 내역 관리 |
| `agent` | LLM 세션, 메시지 이력, OpenAI·Claude·Gemini 연동 |
| `analysis` | 공포·탐욕 지수와 미국 기준금리 수집 |
| `customer` | 고객, 증권사 인증정보, LLM 설정, 정기 작업 구독 |
| `trading` | 토스증권 조회·주문, 시장 일정, 자동매매 |
| `exchange` | 환율 조회 |
| `reporting` | Markdown·PDF·포트폴리오·거시경제 리포트 |
| `notification` | 이메일 메시지와 발송 이력 |
| `eventlog` | 이벤트·메서드 실행 로그와 오류 추적 |
| `common` | 공통 어노테이션, 이벤트, 재시도, 암호화, 시간 |
| `infrastructure` | REST, 캐시, Shell 등 기술 Bean 설정 |

## 데이터 저장

`src/main/resources/db/migration/`의 Flyway 마이그레이션이 데이터베이스 스키마의 기준이며 Hibernate는 적용 후 Entity와 스키마 일치 여부를 검증합니다.

| Schema | 저장 데이터 |
| --- | --- |
| `ACCT` | 계좌, 가상 계좌, 보유 종목, 거래 내역 |
| `AGNT` | AI Agent 세션과 메시지 |
| `CUST` | 고객과 외부 연동 설정 |
| `EVLG` | 이벤트·메서드·오류 실행 로그 |
| `NOTI` | 이메일 발송 이력 |
| `TRAD` | 주문·정정·취소 이력 |

계좌번호, 이메일, 증권사 Secret, LLM API Key 등 민감 데이터는 JPA Converter를 통해 암호화합니다. 검색이 필요한 값만 별도의 결정적 암호화 방식을 사용합니다.

전체 관계와 컬럼은 [`docs/database_erd.md`](docs/database_erd.md), [`docs/database_schema.md`](docs/database_schema.md)를 참고합니다. 변경 절차는 [`docs/database_migrations.md`](docs/database_migrations.md)에 정리되어 있습니다.

## 주요 설정

| 환경 변수 | 기본값 | 설명 |
| --- | --- | --- |
| `DATABASE_ENCRYPTION_KEY` | local/dev 테스트 키 | DB 민감정보 암호화 키. 운영 필수 |
| `BROKER_ORDER_ENABLED` | `false` | 운영 실제 주문 활성화 |
| `AUTO_TRADING_ACCOUNT_ID` | 빈 값 | 자동매매 계좌 ID |
| `AUTO_TRADING_BUY_RATIO` | `0.1` | 주문 가능 금액 대비 매수 비율 |
| `AUTO_TRADING_KR_ENABLED` | `false` | 한국 시장 자동매매 활성화 |
| `AUTO_TRADING_US_ENABLED` | `false` | 미국 시장 자동매매 활성화 |
| `MAIL_HOST` | `localhost` | SMTP 호스트 |
| `MAIL_PORT` | `1025` | SMTP 포트 |
| `MAIL_USERNAME` | 빈 값 | SMTP 사용자 |
| `MAIL_PASSWORD` | 빈 값 | SMTP 비밀번호 |
| `MACROECONOMIC_REPORT_CRON` | `0 0 8 * * *` | 거시경제 리포트 일정 |

증권사와 LLM 인증정보는 환경변수가 아니라 Spring Shell에서 고객별로 등록합니다. 운영에서는 안전한 외부 Secret 관리 수단으로 `DATABASE_ENCRYPTION_KEY`와 DB·SMTP 자격증명을 주입해야 합니다.

## 빌드와 테스트

```bash
# 전체 테스트, JaCoCo 리포트·검증, Modulith 경계 검증
./gradlew --no-daemon test

# 단일 테스트 클래스
./gradlew test --tests 'kr.ai.tomas.reporting.application.service.CreatePortfolioReportServiceTest'

# 애플리케이션 패키징
./gradlew build
```

JaCoCo 라인 커버리지 기준은 제외 대상을 뺀 **100%**입니다. 전체 테스트는 Spring Modulith 경계 검증과 아키텍처 문서 생성도 수행합니다.

## 프로젝트 구조

```text
src/main/java/kr/ai/tomas/
├── account
├── agent
├── analysis
├── common
├── customer
├── eventlog
├── exchange
├── infrastructure
├── notification
├── reporting
└── trading

src/test/java/kr/ai/tomas/   # 운영 코드 패키지를 미러링한 테스트
docs/                       # ADR, DB, 이벤트, 기능 문서
http-client/                # IntelliJ HTTP Client 요청
src/main/resources/         # 프로필 설정, Flyway 마이그레이션, 프롬프트, 폰트, 이미지
reports/                    # 로컬 생성 Markdown/PDF
```

## 문서

- [`docs/TOMAS_v1.md`](docs/TOMAS_v1.md): 초기 기획과 목표
- [`docs/adr/README.md`](docs/adr/README.md): 아키텍처 결정 기록
- [`docs/Convetion.md`](docs/Convetion.md): 코드 컨벤션
- [`docs/event_process.md`](docs/event_process.md): 이벤트 추적과 재시도
- [`docs/spring_shell.md`](docs/spring_shell.md): Shell 사용법
- [`docs/market_data.md`](docs/market_data.md): 시세 조회
- [`docs/market_schedule.md`](docs/market_schedule.md): 시장 일정
- [`docs/order_api.md`](docs/order_api.md): 주문 API
- [`docs/order_amendment_api.md`](docs/order_amendment_api.md): 주문 정정 API
- [`docs/order_cancellation_api.md`](docs/order_cancellation_api.md): 주문 취소 API
- [`docs/stock_order_query.md`](docs/stock_order_query.md): 주문 조회
- [`docs/database_erd.md`](docs/database_erd.md): 데이터베이스 ERD
- [`docs/database_schema.md`](docs/database_schema.md): 테이블 명세
- [`docs/database_migrations.md`](docs/database_migrations.md): Flyway 스키마 변경 절차
- [`docs/test/0001-test-code-and-tdd-guide.md`](docs/test/0001-test-code-and-tdd-guide.md): 테스트·TDD 가이드
- [`docs/test/0002-jacoco-report-guide.md`](docs/test/0002-jacoco-report-guide.md): JaCoCo 가이드
- [`docs/draft/README.md`](docs/draft/README.md): 검토가 필요한 운영·확장 문서 초안

## 개발 규칙

- 코드 스타일은 [`docs/Convetion.md`](docs/Convetion.md)를 따릅니다.
- 새로운 기능은 `Port In → Application Service → Port Out → Adapter` 경계를 유지합니다.
- 이벤트는 `ApplicationEventPublisher`를 직접 사용하지 않고 `ReliableEventPublisher`로 발행합니다.
- 스키마 변경은 신규 Flyway 마이그레이션, Entity, DB 문서, 테스트를 함께 수정합니다.
- 현재 시각은 `Instant.now()` 대신 주입된 `Asia/Seoul` 기준 `Clock`을 사용합니다.
- 민감정보와 전체 계좌번호를 코드, 로그, 문서, Git에 저장하지 않습니다.

AI Agent 협업 규칙은 [`AGENTS.md`](AGENTS.md), [`.ai/README.md`](.ai/README.md), [`.ai/memory.md`](.ai/memory.md)를 먼저 확인합니다.
