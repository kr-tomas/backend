-- TOMAS baseline schema for empty databases.
CREATE SCHEMA IF NOT EXISTS EVLG;

CREATE TABLE IF NOT EXISTS EVLG.org_event_log (
    org_event_id VARCHAR(36) NOT NULL,
    tr_dt VARCHAR(8) NOT NULL,
    tr_tm VARCHAR(8) NOT NULL,
    service_code VARCHAR(4) NOT NULL,
    sequence_number VARCHAR(2) NOT NULL DEFAULT '00',
    CONSTRAINT pk_org_event_log PRIMARY KEY (org_event_id, tr_dt, tr_tm),
    CONSTRAINT ck_org_event_log_original_sequence CHECK (sequence_number = '00')
);

CREATE TABLE IF NOT EXISTS EVLG.trz_event_log (
    org_event_id VARCHAR(36) NOT NULL,
    org_tr_dt VARCHAR(8) NOT NULL,
    org_tr_tm VARCHAR(8) NOT NULL,
    trz_event_id VARCHAR(36) NOT NULL,
    trz_tr_dt VARCHAR(8) NOT NULL,
    trz_tr_tm VARCHAR(8) NOT NULL,
    trz_service_code VARCHAR(4) NOT NULL,
    sequence_number VARCHAR(2) NOT NULL,
    handler_service_code VARCHAR(4) NOT NULL,
    event_name VARCHAR(150) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pk_trz_event_log PRIMARY KEY
        (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number),
    CONSTRAINT fk_trz_event_log_original
        FOREIGN KEY (org_event_id, org_tr_dt, org_tr_tm)
        REFERENCES EVLG.org_event_log (org_event_id, tr_dt, tr_tm),
    CONSTRAINT ck_trz_event_log_transaction_sequence CHECK (sequence_number <> '00')
);

CREATE TABLE IF NOT EXISTS EVLG.trz_method_log (
    trz_event_id VARCHAR(36) NOT NULL,
    trz_tr_dt VARCHAR(8) NOT NULL,
    trz_tr_tm VARCHAR(8) NOT NULL,
    sequence_number VARCHAR(2) NOT NULL,
    method_sequence_number VARCHAR(2) NOT NULL,
    service_code VARCHAR(4) NOT NULL,
    method_signature VARCHAR(500) NOT NULL,
    span_id VARCHAR(32) NOT NULL,
    parent_span_id VARCHAR(32),
    retry_attempt INTEGER NOT NULL DEFAULT 0,
    execution_status VARCHAR(10) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    elapsed_ms BIGINT NOT NULL,
    CONSTRAINT pk_trz_method_log PRIMARY KEY
        (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number, method_sequence_number),
    CONSTRAINT fk_trz_method_log_transaction
        FOREIGN KEY (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number)
        REFERENCES EVLG.trz_event_log (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number),
    CONSTRAINT uq_trz_method_log_span UNIQUE (span_id),
    CONSTRAINT ck_trz_method_log_sequence
        CHECK (method_sequence_number BETWEEN '01' AND '99'),
    CONSTRAINT ck_trz_method_log_retry CHECK (retry_attempt >= 0),
    CONSTRAINT ck_trz_method_log_status CHECK (execution_status IN ('SUCCESS', 'FAILED'))
);

CREATE TABLE IF NOT EXISTS EVLG.error_trz_log (
    trz_event_id VARCHAR(36) NOT NULL,
    trz_tr_dt VARCHAR(8) NOT NULL,
    trz_tr_tm VARCHAR(8) NOT NULL,
    sequence_number VARCHAR(2) NOT NULL,
    method_sequence_number VARCHAR(2) NOT NULL,
    error_code VARCHAR(9) NOT NULL,
    exception_type VARCHAR(255) NOT NULL,
    error_message TEXT,
    stack_trace TEXT NOT NULL,
    CONSTRAINT pk_error_trz_log PRIMARY KEY
        (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number, method_sequence_number),
    CONSTRAINT uq_error_trz_log_transaction
        UNIQUE (trz_event_id, trz_tr_dt, trz_tr_tm),
    CONSTRAINT fk_error_trz_log_method
        FOREIGN KEY (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number, method_sequence_number)
        REFERENCES EVLG.trz_method_log
            (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number, method_sequence_number)
);

CREATE INDEX IF NOT EXISTS idx_trz_event_log_org_event_id
    ON EVLG.trz_event_log (org_event_id);

CREATE INDEX IF NOT EXISTS idx_trz_event_log_sequence
    ON EVLG.trz_event_log (org_event_id, sequence_number);

CREATE INDEX IF NOT EXISTS idx_trz_method_log_completed_at
    ON EVLG.trz_method_log (completed_at);

CREATE INDEX IF NOT EXISTS idx_trz_method_log_status
    ON EVLG.trz_method_log (execution_status, completed_at);

CREATE SCHEMA IF NOT EXISTS NOTI;

CREATE TABLE IF NOT EXISTS NOTI.email_delivery_history (
    org_event_id VARCHAR(36) NOT NULL,
    tr_dt VARCHAR(8) NOT NULL,
    tr_tm VARCHAR(8) NOT NULL,
    delivery_status VARCHAR(10) NOT NULL,
    error_code VARCHAR(9),
    masked_local_part VARCHAR(512) NOT NULL,
    email_domain VARCHAR(512) NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT pk_email_delivery_history PRIMARY KEY (org_event_id, tr_dt, tr_tm),
    CONSTRAINT ck_email_delivery_history_status
        CHECK (delivery_status IN ('PREPARING', 'SUCCESS', 'FAILED'))
);

CREATE INDEX IF NOT EXISTS idx_email_delivery_history_status
    ON NOTI.email_delivery_history (delivery_status, completed_at);

CREATE INDEX IF NOT EXISTS idx_email_delivery_history_domain
    ON NOTI.email_delivery_history (email_domain);

CREATE SCHEMA IF NOT EXISTS TRAD;

CREATE SCHEMA IF NOT EXISTS ACCT;

CREATE TABLE IF NOT EXISTS ACCT.account (
    account_id VARCHAR(36) PRIMARY KEY,
    customer_id VARCHAR(36) NOT NULL,
    broker VARCHAR(20) NOT NULL,
    account_number VARCHAR(512) NOT NULL,
    account_name VARCHAR(100) NOT NULL,
    registered_amount NUMERIC(20,4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT uq_brokerage_account UNIQUE (customer_id, broker, account_number)
);

CREATE INDEX IF NOT EXISTS idx_account_customer_id
    ON ACCT.account (customer_id);

CREATE TABLE IF NOT EXISTS ACCT.virtual_account (
    account_id VARCHAR(36) PRIMARY KEY,
    brokerage_account_id VARCHAR(36) NOT NULL,
    account_number VARCHAR(20) NOT NULL,
    account_name VARCHAR(100) NOT NULL,
    registered_amount NUMERIC(20,4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_virtual_account_brokerage
        FOREIGN KEY (brokerage_account_id) REFERENCES ACCT.account (account_id),
    CONSTRAINT uq_virtual_account_name UNIQUE (brokerage_account_id, account_name)
);

CREATE TABLE IF NOT EXISTS ACCT.toss_brokerage_account (
    account_id VARCHAR(36) PRIMARY KEY,
    account_sequence INTEGER NOT NULL,
    CONSTRAINT fk_toss_brokerage_account
        FOREIGN KEY (account_id) REFERENCES ACCT.account (account_id),
    CONSTRAINT ck_toss_brokerage_account_sequence CHECK (account_sequence > 0)
);

-- account_id references either ACCT.account or ACCT.virtual_account; no FK since it spans two tables.
CREATE TABLE IF NOT EXISTS ACCT.account_holding (
    account_id VARCHAR(36) NOT NULL,
    market VARCHAR(10) NOT NULL,
    symbol VARCHAR(6) NOT NULL,
    quantity NUMERIC(20,4) NOT NULL,
    average_price NUMERIC(20,4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    PRIMARY KEY (account_id, market, symbol)
);

-- account_id references either ACCT.account or ACCT.virtual_account; no FK since it spans two tables.
CREATE TABLE IF NOT EXISTS ACCT.account_transaction (
    transaction_id VARCHAR(36) PRIMARY KEY,
    account_id VARCHAR(36) NOT NULL,
    account_number VARCHAR(512) NOT NULL,
    broker_transaction_id VARCHAR(512),
    transaction_type VARCHAR(30) NOT NULL,
    market VARCHAR(10),
    symbol VARCHAR(6),
    quantity NUMERIC(20,4),
    unit_price NUMERIC(20,4),
    amount NUMERIC(20,4) NOT NULL,
    currency VARCHAR(3) NOT NULL,
    transacted_at TIMESTAMP WITH TIME ZONE NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE INDEX IF NOT EXISTS idx_virtual_account_brokerage
    ON ACCT.virtual_account (brokerage_account_id);

CREATE INDEX IF NOT EXISTS idx_account_transaction_account_date
    ON ACCT.account_transaction (account_id, transacted_at);

CREATE TABLE IF NOT EXISTS TRAD.order_history (
    client_order_id VARCHAR(36) PRIMARY KEY,
    org_event_id VARCHAR(36) NOT NULL,
    tr_dt VARCHAR(8) NOT NULL,
    tr_tm VARCHAR(8) NOT NULL,
    broker VARCHAR(20) NOT NULL,
    account_number VARCHAR(512) NOT NULL,
    market VARCHAR(10) NOT NULL,
    symbol VARCHAR(6) NOT NULL,
    side VARCHAR(10) NOT NULL,
    order_type VARCHAR(10) NOT NULL,
    quantity NUMERIC(20,4) NOT NULL,
    price NUMERIC(20,4),
    currency VARCHAR(3) NOT NULL,
    status VARCHAR(10) NOT NULL,
    broker_order_id VARCHAR(100),
    error_code VARCHAR(9),
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT ck_order_history_status
        CHECK (status IN ('READY', 'SUCCESS', 'FAILED', 'CANCEL')),
    CONSTRAINT ck_order_history_order_type
        CHECK (order_type IN ('LIMIT', 'MARKET')),
    CONSTRAINT ck_order_history_side
        CHECK (side IN ('BUY', 'SELL')),
    CONSTRAINT uk_order_history_broker_order_id
        UNIQUE (broker_order_id)
);

CREATE INDEX IF NOT EXISTS idx_order_history_status
    ON TRAD.order_history (status);

CREATE INDEX IF NOT EXISTS idx_order_history_org_event
    ON TRAD.order_history (org_event_id);

CREATE TABLE IF NOT EXISTS TRAD.order_amendment_history (
    client_order_id VARCHAR(36) PRIMARY KEY,
    org_event_id VARCHAR(36) NOT NULL,
    tr_dt VARCHAR(8) NOT NULL,
    tr_tm VARCHAR(8) NOT NULL,
    account_sequence INTEGER NOT NULL,
    original_broker_order_id VARCHAR(100) NOT NULL,
    amended_broker_order_id VARCHAR(100),
    order_type VARCHAR(10) NOT NULL,
    quantity NUMERIC(20,4),
    price NUMERIC(20,4),
    status VARCHAR(10) NOT NULL,
    error_code VARCHAR(9),
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_order_amendment_history_order
        FOREIGN KEY (client_order_id) REFERENCES TRAD.order_history (client_order_id),
    CONSTRAINT ck_order_amendment_history_status
        CHECK (status IN ('READY', 'SUCCESS', 'FAILED')),
    CONSTRAINT ck_order_amendment_history_order_type
        CHECK (order_type IN ('LIMIT', 'MARKET')),
    CONSTRAINT uk_order_amendment_original_broker_order
        UNIQUE (original_broker_order_id)
);

CREATE INDEX IF NOT EXISTS idx_order_amendment_org_event
    ON TRAD.order_amendment_history (org_event_id);

CREATE TABLE IF NOT EXISTS TRAD.order_cancellation_history (
    client_order_id VARCHAR(36) PRIMARY KEY,
    org_event_id VARCHAR(36) NOT NULL,
    tr_dt VARCHAR(8) NOT NULL,
    tr_tm VARCHAR(8) NOT NULL,
    account_sequence INTEGER NOT NULL,
    original_broker_order_id VARCHAR(100) NOT NULL,
    cancelled_broker_order_id VARCHAR(100),
    quantity NUMERIC(20,4),
    status VARCHAR(10) NOT NULL,
    error_code VARCHAR(9),
    completed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_order_cancellation_history_order
        FOREIGN KEY (client_order_id) REFERENCES TRAD.order_history (client_order_id),
    CONSTRAINT ck_order_cancellation_history_status
        CHECK (status IN ('READY', 'SUCCESS', 'FAILED')),
    CONSTRAINT uk_order_cancellation_original_broker_order
        UNIQUE (original_broker_order_id)
);

CREATE INDEX IF NOT EXISTS idx_order_cancellation_org_event
    ON TRAD.order_cancellation_history (org_event_id);

CREATE SCHEMA IF NOT EXISTS CUST;

CREATE TABLE IF NOT EXISTS CUST.customer (
    customer_id VARCHAR(36) PRIMARY KEY,
    nickname VARCHAR(50) NOT NULL,
    email_address VARCHAR(1024) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT uk_customer_email_address UNIQUE (email_address)
);

CREATE TABLE IF NOT EXISTS CUST.customer_broker (
    customer_id VARCHAR(36) NOT NULL,
    broker VARCHAR(20) NOT NULL,
    client_id VARCHAR(512) NOT NULL,
    client_secret VARCHAR(1024) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT pk_customer_broker PRIMARY KEY (customer_id, broker),
    CONSTRAINT fk_customer_broker_customer
        FOREIGN KEY (customer_id) REFERENCES CUST.customer (customer_id)
);

CREATE TABLE IF NOT EXISTS CUST.customer_llm (
    customer_llm_id UUID PRIMARY KEY,
    customer_id VARCHAR(36) NOT NULL,
    provider VARCHAR(20) NOT NULL,
    api_key VARCHAR(1024) NOT NULL,
    model VARCHAR(100) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT uk_customer_llm UNIQUE (customer_id, provider),
    CONSTRAINT fk_customer_llm_customer
        FOREIGN KEY (customer_id) REFERENCES CUST.customer (customer_id),
    CONSTRAINT ck_customer_llm_provider
        CHECK (provider IN ('CHATGPT', 'CLAUDE', 'GEMINI'))
);

CREATE TABLE IF NOT EXISTS CUST.customer_auto_trading (
    customer_id VARCHAR(36) PRIMARY KEY,
    llm_provider VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_customer_auto_trading_customer
        FOREIGN KEY (customer_id) REFERENCES CUST.customer (customer_id),
    CONSTRAINT ck_customer_auto_trading_llm_provider
        CHECK (llm_provider IN ('CHATGPT', 'CLAUDE', 'GEMINI'))
);

CREATE TABLE IF NOT EXISTS CUST.customer_scheduled_job (
    customer_id VARCHAR(36) NOT NULL,
    job_type VARCHAR(50) NOT NULL,
    enabled BOOLEAN NOT NULL,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT pk_customer_scheduled_job PRIMARY KEY (customer_id, job_type),
    CONSTRAINT fk_customer_scheduled_job_customer
        FOREIGN KEY (customer_id) REFERENCES CUST.customer (customer_id),
    CONSTRAINT ck_customer_scheduled_job_type
        CHECK (job_type IN ('MACROECONOMIC_REPORT'))
);

CREATE INDEX IF NOT EXISTS idx_customer_scheduled_job_enabled
    ON CUST.customer_scheduled_job (job_type, enabled);

CREATE SCHEMA IF NOT EXISTS AGNT;

CREATE TABLE IF NOT EXISTS AGNT.agent_session (
    session_id VARCHAR(36) PRIMARY KEY,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL
);

CREATE TABLE IF NOT EXISTS AGNT.agent_message (
    message_id VARCHAR(36) PRIMARY KEY,
    session_id VARCHAR(36) NOT NULL,
    role VARCHAR(16) NOT NULL,
    content TEXT NOT NULL,
    provider VARCHAR(16),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP NOT NULL,
    CONSTRAINT fk_agent_message_session
        FOREIGN KEY (session_id) REFERENCES AGNT.agent_session (session_id),
    CONSTRAINT ck_agent_message_role CHECK (role IN ('USER', 'ASSISTANT')),
    CONSTRAINT ck_agent_message_provider CHECK (provider IS NULL OR provider IN ('CHATGPT', 'CLAUDE', 'GEMINI'))
);

CREATE INDEX IF NOT EXISTS idx_agent_message_session_id
    ON AGNT.agent_message (session_id);
