# **AI 주식 매매 자동화 프로그램 프로젝트 개요**

> 이 문서는 프로젝트 시작 시 작성한 초기 기획 원문이다. 현재 구현 상태와 실행 방법은 루트 [`README.md`](../README.md), 아키텍처 결정은 [`docs/adr/`](adr/README.md)를 기준으로 확인한다.

> **Trading Operations & Market Analytics System**

>⚠️ 해당 프로젝트는 **생성형 AI를 적극적으로 활용**하여 프로젝트를 진행합니다.
> 대부분의 기획들은 생성형 AI가 내용을 작성합니다.

## **1. 프로젝트 목적**

증권사 API와 AI를 결합하여 주식 매매, 시장 분석, 보유 종목 평가, 리포트 생성, 문서 저장 및 전송을 자동화하는 Shell 기반 Spring Boot 프로그램을 개발한다.

초기 목표는 웹 서비스가 아닌 단순 실행형 프로그램이다.

```bash
java -jar ai-stock-trader.jar
```

실행 후 설정된 스케줄에 따라 자동으로 동작한다.

------

## **2. 핵심 기능**

### **2.1 주식 매매**

프로그램은 증권사 API를 통해 다음 기능을 수행한다.

- 현재가 조회
- 계좌 잔고 조회
- 보유 종목 조회
- 매수 주문
- 매도 주문
- 주문 체결 내역 조회

단, 실제 매매 전 AI 판단과 리스크 검증을 반드시 거친다.

------

### **2.2 AI 기반 매매 의사결정**

매매 후보 종목이 발생하면 AI에게 다음 정보를 전달한다.

- 종목명
- 현재가
- 보유 여부
- 보유 수량
- 평균 매수가
- 최근 가격 흐름
- 시장 상황
- 뉴스 요약
- 사용자 투자 전략
- 리스크 한도

AI는 다음 중 하나의 의견을 반환한다.

- BUY
- SELL
- HOLD
- WATCH

AI 의견만으로 즉시 매매하지 않고, 내부 Risk Rule을 추가로 검증한다.

------

### **2.3 매매 리포트 생성**

매수 또는 매도가 발생하면 자동으로 Markdown 리포트를 작성한다.

리포트 내용은 다음을 포함한다.

- 매매 일시
- 종목명
- 매수/매도 구분
- 체결 가격
- 체결 수량
- AI 판단 요약
- 매매 근거
- 리스크 요인
- 향후 대응 계획

작성된 Markdown은 PDF 또는 이미지로 변환하여 저장 및 전송한다.

------

### **2.4 시장 리포트 배치**

정해진 시간마다 AI를 활용하여 시장 리포트를 생성한다.

예시:

- 매일 오전 7시: 미국장 마감 리포트
- 매일 장 시작 전: 국내장 준비 리포트
- 매일 장 마감 후: 보유 종목 평가 리포트
- 주 1회: 포트폴리오 종합 리포트

------

### **2.5 보유 종목 평가**

장이 닫힌 후 보유 종목을 평가한다.

평가 항목은 다음과 같다.

- 당일 수익률
- 누적 수익률
- 변동성
- 매수 이유가 아직 유효한지
- 손절/익절 기준 도달 여부
- 내일 대응 전략

------

## **3. 도메인 구성**

프로젝트는 4개의 핵심 도메인으로 구성한다.

```text
1. Trading Domain
2. AI Domain
3. Report Domain
4. Document Domain
```

------

## **4. 도메인별 역할**

## **4.1 Trading Domain**

주식 매매와 증권사 API 연동을 담당한다.

### **주요 책임**

- 계좌 조회
- 잔고 조회
- 보유 종목 조회
- 현재가 조회
- 주문 요청
- 체결 내역 조회
- 매매 가능 여부 판단

### **주요 클래스 예시**

```text
trading
 ├─ BrokerClient
 ├─ KisBrokerClient
 ├─ StockPriceService
 ├─ AccountService
 ├─ OrderService
 ├─ PortfolioService
 ├─ TradeDecisionService
 └─ RiskValidator
```

------

## **4.2 AI Domain**

AI에게 질문하고 응답을 해석하는 역할을 담당한다.

### **주요 책임**

- AI 프롬프트 생성
- AI API 호출
- AI 응답 파싱
- 매매 의견 생성
- 시장 분석 요청
- 보유 종목 평가 요청

### **주요 클래스 예시**

```text
ai
 ├─ AiClient
 ├─ OpenAiClient
 ├─ PromptTemplateService
 ├─ AiDecisionService
 ├─ AiMarketReportService
 ├─ AiPortfolioReviewService
 └─ AiResponseParser
```

------

## **4.3 Report Domain**

Markdown 리포트 내용을 생성한다.

### **주요 책임**

- 매매 리포트 작성
- 시장 리포트 작성
- 보유 종목 리포트 작성
- 다음날 매매 계획 작성
- Markdown 템플릿 관리

### **주요 클래스 예시**

```text
report
 ├─ ReportService
 ├─ TradeReportWriter
 ├─ MarketReportWriter
 ├─ PortfolioReportWriter
 ├─ DailyPlanReportWriter
 └─ MarkdownTemplateRenderer
```

------

## **4.4 Document Domain**

Markdown 문서를 PDF 또는 이미지로 변환하고 저장/전송한다.

### **주요 책임**

- Markdown 저장
- PDF 변환
- PDF 이미지 변환
- 로컬 파일 저장
- 이메일/텔레그램/디스코드 전송

### **주요 클래스 예시**

```text
document
 ├─ DocumentService
 ├─ MarkdownFileStorage
 ├─ PdfGenerator
 ├─ ImageGenerator
 ├─ FileStorageService
 └─ MessageSender
```

------

## **5. 전체 실행 흐름**

### **5.1 매매 흐름**

```text
1. 종목 데이터 조회
2. 매매 후보 판단
3. AI에게 의견 요청
4. AI 응답 수신
5. RiskValidator 검증
6. 매수/매도 실행
7. 체결 결과 조회
8. Markdown 리포트 생성
9. PDF 또는 이미지 변환
10. 저장 및 사용자 전송
```

------

### **5.2 장 시작 전 리포트 흐름**

```text
1. 미국장 주요 지수 조회
2. 주요 뉴스 조회
3. 환율/금리/원자재 정보 조회
4. AI 시장 분석 요청
5. Markdown 리포트 생성
6. PDF 변환
7. 사용자 전송
```

------

### **5.3 장 마감 후 평가 흐름**

```text
1. 보유 종목 조회
2. 당일 수익률 계산
3. AI에게 종목별 평가 요청
4. 내일 매매 계획 생성
5. Markdown 리포트 작성
6. PDF 변환
7. 사용자 전송
```

------

## **6. 추가로 반드시 필요한 요소**

## **6.1 Risk Management**

AI 의견만 믿고 매매하면 위험하다.

따라서 아래 규칙을 별도로 둔다.

- 1회 매수 최대 금액
- 종목당 최대 투자 비중
- 하루 최대 매매 횟수
- 하루 최대 손실 한도
- 손절 기준
- 익절 기준
- AI 응답 실패 시 매매 금지
- 데이터 부족 시 매매 금지

------

## **6.2 Dry Run 모드**

초기에는 실제 매매하지 않고 가상 주문만 수행한다.

```yaml
trading:
  mode: DRY_RUN
```

운영 전환 시:

```yaml
trading:
  mode: REAL
```

------

## **6.3 Audit Log**

모든 판단과 주문은 기록해야 한다.

저장 대상:

- AI 요청 내용
- AI 응답 내용
- 매매 판단
- 주문 요청
- 주문 결과
- 리포트 파일 경로

------

## **6.4 Config 기반 전략 관리**

전략은 코드에 박지 말고 설정 파일로 관리한다.

```yaml
strategy:
  max-buy-amount: 500000
  max-position-rate: 0.2
  stop-loss-rate: -0.08
  take-profit-rate: 0.15
  allow-auto-trade: false
```

------

## **7. 추천 패키지 구조**

```text
com.example.aistock
 ├─ AistockApplication
 ├─ trading
 │   ├─ client
 │   ├─ service
 │   ├─ domain
 │   └─ dto
 ├─ ai
 │   ├─ client
 │   ├─ prompt
 │   ├─ service
 │   └─ dto
 ├─ report
 │   ├─ writer
 │   ├─ template
 │   └─ service
 ├─ document
 │   ├─ pdf
 │   ├─ image
 │   ├─ storage
 │   └─ sender
 ├─ batch
 │   ├─ MarketOpenReportJob
 │   ├─ MarketCloseReviewJob
 │   ├─ PortfolioReportJob
 │   └─ TradeExecutionJob
 ├─ common
 │   ├─ config
 │   ├─ exception
 │   ├─ logging
 │   └─ util
 └─ audit
     ├─ AuditLog
     └─ AuditLogService
```

------

## **8. MVP 개발 순서**

### **1단계: 리포트 자동 생성**

- AI API 연동
- Markdown 리포트 생성
- PDF 변환
- 로컬 저장

### **2단계: 증권사 API 조회**

- 현재가 조회
- 계좌 조회
- 보유 종목 조회

### **3단계: AI 보유 종목 평가**

- 보유 종목 데이터 전달
- AI 평가 생성
- 장 마감 리포트 작성

### **4단계: Dry Run 매매 판단**

- AI 매매 판단
- Risk Rule 검증
- 가상 주문 기록
- 매매 리포트 생성

### **5단계: 실제 주문 연동**

- 실제 매수/매도 API 연결
- 주문 결과 저장
- 체결 리포트 생성

------

## **9. 기술 스택**

```text
Language: Java 17
Framework: Spring Boot
Build Tool: Gradle
Scheduler: Spring Scheduler
HTTP Client: WebClient
Template: Mustache / Freemarker
Markdown: CommonMark
PDF: OpenHTMLToPDF / Flying Saucer
Storage: Local File System
DB: H2 → PostgreSQL 또는 MySQL
AI API: OpenAI API
Broker API: 한국투자증권 API 등
Notification: Email / Telegram / Discord
```

------

## **10. 최종 목표**

이 프로젝트의 최종 목표는 다음과 같다.

```text
AI가 시장을 분석하고,
내 보유 종목을 평가하고,
매매 판단을 보조하며,
매매 결과와 투자 계획을 자동으로 문서화하는
개인용 AI 투자 비서 프로그램을 만든다.
```

단, AI는 최종 의사결정자가 아니라 투자 판단을 보조하는 분석 도구로 사용한다.

# 질문.

---

<details>
  <summary>첫 번째 기획</summary>
  너는 이제부터 PM 및 전문 개발자야.
그리고 마크다운으로 문서를 작성할 줄 아는 비서 역할도 해야 해.

간단하게 내 프로젝트 개요를 설명해 줄게.
증권사 API와 AI를 결합한 주식 매매 프로그램을 만들 거야
기본적인 구조는 아래와 같은 흐름을 가지고 굴러가.

1. 프로그램은 주식을 매매 할 수 있다.
2. 프로그램은 주식을 매매할 때 AI의 의견을 물어본 뒤 의사결정을 한다.
   2.1. 만약 주식을 매매했다면 리포트를 마크다운 형식으로 작성하고, PDF 혹은 이미지로 변환하여 사용자에게 저장 및 전송한다.
3. 프로그램은 AI를 활용하여 주기적으로 현재 시장에 대한 리포트를 마크다운 형식으로 작성한다. (배치)
4. 프로그램은 AI를 활용하여 주기적으로 가지고 있는 주식들에 대한 리포트를 마크다운 형식으로 작성한다.
5. 프로그램은 AI를 활용하여 장이 열리기 전에 미국 장에 대한 리포트를 작성하여 사용자에게 저장 및 전송한다.
   단 리포트는 마크다운 형식으로 작성하여 PDF 혹은 PDF를 이미지로 변환하여 사용자에게 저장 및 전송한다.
6. 프로그램은 AI를 활용하여 장이 닫힌 후 내가 가지고 있는 주식들에 대해 평가를 한다.
   6.1. 그리고 내일 주식 매매 관련된 계획을 구상한다.

개발환경은 Java 를 활용하고, Spring Boot 를 활용할 예정이야.
최대한 빠르게 개발하여 적용할 수 있게 Shell에서 돌아가는 형식으로 할거야. 단순 실행만하면 자동으로 동작하는 형식.

기본적으로 프로젝트를 구성할 때 총 3개 혹은 4개의 도메인으로 구성할거야

1. 주식 매매
2. AI 활용
3. 리포트 작성
4. 문서 제작 및 저장, 전송

해당 도메인을 활용하여 조립하는 형식으로 프로그램을 만들거야.
위 같은 내용을 토대로 프로젝트를 만들어봐

그리고 부족한 부분이 있으면 내용을 추가해봐.

</details>
