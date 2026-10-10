# 데이터베이스 ERD

`src/main/resources/db/migration/`에 선언된 물리 테이블과 외래 키를 기준으로 작성한다. 컬럼 상세와 제약 조건은 [데이터베이스 테이블 명세](database_schema.md)를 참고한다.

## 전체 스키마

```mermaid
erDiagram
	EVLG_ORG_EVENT_LOG ||--o{ EVLG_TRZ_EVENT_LOG : "원거래"
	EVLG_TRZ_EVENT_LOG ||--o{ EVLG_TRZ_METHOD_LOG : "처리 메서드"
	EVLG_TRZ_METHOD_LOG ||--o| EVLG_ERROR_TRZ_LOG : "실패 상세"
	NOTI_EMAIL_DELIVERY_HISTORY {
		char org_event_id PK
		char tr_dt PK
		char tr_tm PK
		varchar delivery_status
	}

	ACCT_ACCOUNT ||--o{ ACCT_VIRTUAL_ACCOUNT : "실계좌-가상계좌"
	ACCT_ACCOUNT ||--o| ACCT_TOSS_BROKERAGE_ACCOUNT : "토스 계좌 정보"
	ACCT_ACCOUNT ||--o{ ACCT_ACCOUNT_HOLDING : "보유 종목"
	ACCT_ACCOUNT ||--o{ ACCT_ACCOUNT_TRANSACTION : "거래 내역"

	TRAD_ORDER_HISTORY ||--o| TRAD_ORDER_AMENDMENT_HISTORY : "주문 정정"
	TRAD_ORDER_HISTORY ||--o| TRAD_ORDER_CANCELLATION_HISTORY : "주문 취소"

	CUST_CUSTOMER ||--o{ CUST_CUSTOMER_BROKER : "등록 증권사"
	CUST_CUSTOMER ||--o{ CUST_CUSTOMER_LLM : "LLM 설정"
	CUST_CUSTOMER ||--o| CUST_CUSTOMER_AUTO_TRADING : "자동매매 LLM"
	CUST_CUSTOMER ||--o{ CUST_CUSTOMER_SCHEDULED_JOB : "정기 작업 구독"

	AGNT_AGENT_SESSION ||--o{ AGNT_AGENT_MESSAGE : "대화 메시지"
```

- `NOTI.email_delivery_history`는 다른 테이블과 물리 외래 키가 없는 독립 이력 테이블이다.
- 이벤트 ID와 원거래 ID처럼 업무상 연결되는 값이 있어도 Flyway 마이그레이션에 외래 키가 없으면 ERD 관계로 표시하지 않는다.

## 고객

```mermaid
erDiagram
	CUST_CUSTOMER {
		char customer_id PK
		varchar nickname
		varchar email_address UK
	}

	CUST_CUSTOMER_BROKER {
		char customer_id PK, FK
		varchar broker PK
		varchar client_id
		varchar client_secret
	}

	CUST_CUSTOMER_SCHEDULED_JOB {
		char customer_id PK, FK
		varchar job_type PK
		boolean enabled
	}

	CUST_CUSTOMER_LLM {
		uuid customer_llm_id PK
		char customer_id FK
		varchar provider
		varchar api_key
		varchar model
	}

	CUST_CUSTOMER_AUTO_TRADING {
		char customer_id PK, FK
		varchar llm_provider
	}

	CUST_CUSTOMER ||--o{ CUST_CUSTOMER_BROKER : "customer_id"
	CUST_CUSTOMER ||--o{ CUST_CUSTOMER_LLM : "customer_id"
	CUST_CUSTOMER ||--o| CUST_CUSTOMER_AUTO_TRADING : "customer_id"
	CUST_CUSTOMER ||--o{ CUST_CUSTOMER_SCHEDULED_JOB : "customer_id"
```

## 이벤트 로그

```mermaid
erDiagram
	EVLG_ORG_EVENT_LOG {
		char org_event_id PK
		char tr_dt PK
		char tr_tm PK
		char service_code
		char sequence_number
	}

	EVLG_TRZ_EVENT_LOG {
		char trz_event_id PK
		char trz_tr_dt PK
		char trz_tr_tm PK
		char sequence_number PK
		char org_event_id FK
		char org_tr_dt FK
		char org_tr_tm FK
		varchar event_name
	}

	EVLG_TRZ_METHOD_LOG {
		char trz_event_id PK, FK
		char trz_tr_dt PK, FK
		char trz_tr_tm PK, FK
		char sequence_number PK, FK
		char method_sequence_number PK
		char span_id UK
		varchar execution_status
	}

	EVLG_ERROR_TRZ_LOG {
		char trz_event_id PK, FK
		char trz_tr_dt PK, FK
		char trz_tr_tm PK, FK
		char sequence_number PK, FK
		char method_sequence_number PK, FK
		char error_code
		varchar exception_type
	}

	EVLG_ORG_EVENT_LOG ||--o{ EVLG_TRZ_EVENT_LOG : "org_event_id + 일시"
	EVLG_TRZ_EVENT_LOG ||--o{ EVLG_TRZ_METHOD_LOG : "trz_event_id + 일시 + 순번"
	EVLG_TRZ_METHOD_LOG ||--o| EVLG_ERROR_TRZ_LOG : "메서드 실행 키"
```

## 계좌

```mermaid
erDiagram
	ACCT_ACCOUNT {
		char account_id PK
		char customer_id
		varchar broker
		varchar account_number
		varchar account_name
		numeric registered_amount
		varchar currency
	}

	ACCT_VIRTUAL_ACCOUNT {
		char account_id PK
		char brokerage_account_id FK
		varchar account_number
		varchar account_name
		numeric registered_amount
		varchar currency
	}

	ACCT_TOSS_BROKERAGE_ACCOUNT {
		char account_id PK, FK
		integer account_sequence
	}

	ACCT_ACCOUNT_HOLDING {
		char account_id PK, FK
		varchar market PK
		varchar symbol PK
		numeric quantity
		numeric average_price
		varchar currency
	}

	ACCT_ACCOUNT_TRANSACTION {
		char transaction_id PK
		char account_id FK
		varchar broker_transaction_id
		varchar transaction_type
		numeric amount
		varchar currency
	}

	ACCT_ACCOUNT ||--o{ ACCT_VIRTUAL_ACCOUNT : "brokerage_account_id"
	ACCT_ACCOUNT ||--o| ACCT_TOSS_BROKERAGE_ACCOUNT : "account_id"
	ACCT_ACCOUNT ||--o{ ACCT_ACCOUNT_HOLDING : "account_id"
	ACCT_ACCOUNT ||--o{ ACCT_ACCOUNT_TRANSACTION : "account_id"
```

실제 증권사 계좌는 `ACCT.account`, 가상 계좌는 `ACCT.virtual_account`에 분리해 저장한다. 실제 계좌는 모듈 간 FK 없이 `customer_id`로 소유 고객을 식별하고, 가상 계좌는 `brokerage_account_id`로 하나의 실제 계좌를 참조한다.

## 주문과 정정·취소

```mermaid
erDiagram
	TRAD_ORDER_HISTORY {
		varchar client_order_id PK
		char org_event_id
		varchar broker
		varchar account_number
		varchar market
		varchar symbol
		varchar side
		varchar order_type
		numeric quantity
		numeric price
		varchar status
		varchar broker_order_id UK
	}

	TRAD_ORDER_AMENDMENT_HISTORY {
		varchar client_order_id PK, FK
		char org_event_id
		integer account_sequence
		varchar original_broker_order_id UK
		varchar amended_broker_order_id
		varchar order_type
		numeric quantity
		numeric price
		varchar status
		char error_code
	}

	TRAD_ORDER_CANCELLATION_HISTORY {
		varchar client_order_id PK, FK
		char org_event_id
		integer account_sequence
		varchar original_broker_order_id UK
		varchar cancelled_broker_order_id
		numeric quantity
		varchar status
		char error_code
	}

	TRAD_ORDER_HISTORY ||--o| TRAD_ORDER_AMENDMENT_HISTORY : "client_order_id 공유 PK"
	TRAD_ORDER_HISTORY ||--o| TRAD_ORDER_CANCELLATION_HISTORY : "client_order_id 공유 PK"
```

- 주문 하나에는 최근 정정 이력이 없거나 하나만 존재한다.
- 정정 테이블의 `client_order_id`는 PK이면서 주문 테이블을 참조하는 FK다.
- 정정 성공 시 토스증권이 발급한 `amended_broker_order_id`를 주문의 현재 `broker_order_id`로 교체한다.
- 주문 하나에는 최근 취소 이력이 없거나 하나만 존재한다.
- 취소 테이블의 `client_order_id`는 PK이면서 주문 테이블을 참조하는 FK다.

## AI 에이전트

```mermaid
erDiagram
	AGNT_AGENT_SESSION {
		char session_id PK
	}

	AGNT_AGENT_MESSAGE {
		char message_id PK
		char session_id FK
		varchar role
		text content
		varchar provider
	}

	AGNT_AGENT_SESSION ||--o{ AGNT_AGENT_MESSAGE : "session_id"
```
