CREATE TABLE IF NOT EXISTS org_event_log (
    org_event_id UUID NOT NULL,
    tr_dt CHAR(8) NOT NULL,
    tr_tm CHAR(8) NOT NULL,
    service_code CHAR(4) NOT NULL,
    sequence_number CHAR(2) NOT NULL DEFAULT '00',
    CONSTRAINT pk_org_event_log PRIMARY KEY (org_event_id, tr_dt, tr_tm),
    CONSTRAINT ck_org_event_log_original_sequence CHECK (sequence_number = '00')
);

CREATE TABLE IF NOT EXISTS trz_event_log (
    org_event_id UUID NOT NULL,
    org_tr_dt CHAR(8) NOT NULL,
    org_tr_tm CHAR(8) NOT NULL,
    trz_event_id UUID NOT NULL,
    trz_tr_dt CHAR(8) NOT NULL,
    trz_tr_tm CHAR(8) NOT NULL,
    trz_service_code CHAR(4) NOT NULL,
    sequence_number CHAR(2) NOT NULL,
    handler_service_code CHAR(4) NOT NULL,
    event_name VARCHAR(150) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    CONSTRAINT pk_trz_event_log PRIMARY KEY
        (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number),
    CONSTRAINT fk_trz_event_log_original
        FOREIGN KEY (org_event_id, org_tr_dt, org_tr_tm)
        REFERENCES org_event_log (org_event_id, tr_dt, tr_tm),
    CONSTRAINT ck_trz_event_log_transaction_sequence CHECK (sequence_number <> '00')
);

CREATE TABLE IF NOT EXISTS trz_method_log (
    trz_event_id UUID NOT NULL,
    trz_tr_dt CHAR(8) NOT NULL,
    trz_tr_tm CHAR(8) NOT NULL,
    sequence_number CHAR(2) NOT NULL,
    method_sequence_number CHAR(2) NOT NULL,
    service_code CHAR(4) NOT NULL,
    method_signature VARCHAR(500) NOT NULL,
    span_id UUID NOT NULL,
    parent_span_id UUID,
    retry_attempt INTEGER NOT NULL DEFAULT 0,
    execution_status VARCHAR(10) NOT NULL,
    started_at TIMESTAMP WITH TIME ZONE NOT NULL,
    completed_at TIMESTAMP WITH TIME ZONE NOT NULL,
    elapsed_ms BIGINT NOT NULL,
    CONSTRAINT pk_trz_method_log PRIMARY KEY
        (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number, method_sequence_number),
    CONSTRAINT fk_trz_method_log_transaction
        FOREIGN KEY (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number)
        REFERENCES trz_event_log (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number),
    CONSTRAINT uq_trz_method_log_span UNIQUE (span_id),
    CONSTRAINT ck_trz_method_log_sequence
        CHECK (method_sequence_number BETWEEN '01' AND '99'),
    CONSTRAINT ck_trz_method_log_retry CHECK (retry_attempt >= 0),
    CONSTRAINT ck_trz_method_log_status CHECK (execution_status IN ('SUCCESS', 'FAILED'))
);

CREATE TABLE IF NOT EXISTS error_trz_log (
    trz_event_id UUID NOT NULL,
    trz_tr_dt CHAR(8) NOT NULL,
    trz_tr_tm CHAR(8) NOT NULL,
    sequence_number CHAR(2) NOT NULL,
    method_sequence_number CHAR(2) NOT NULL,
    error_code CHAR(9) NOT NULL,
    exception_type VARCHAR(255) NOT NULL,
    error_message VARCHAR(2000),
    stack_trace CLOB NOT NULL,
    CONSTRAINT pk_error_trz_log PRIMARY KEY
        (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number, method_sequence_number),
    CONSTRAINT uq_error_trz_log_transaction
        UNIQUE (trz_event_id, trz_tr_dt, trz_tr_tm),
    CONSTRAINT fk_error_trz_log_method
        FOREIGN KEY (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number, method_sequence_number)
        REFERENCES trz_method_log
            (trz_event_id, trz_tr_dt, trz_tr_tm, sequence_number, method_sequence_number)
);

CREATE INDEX IF NOT EXISTS idx_trz_event_log_org_event_id
    ON trz_event_log (org_event_id);

CREATE INDEX IF NOT EXISTS idx_trz_event_log_sequence
    ON trz_event_log (org_event_id, sequence_number);

CREATE INDEX IF NOT EXISTS idx_trz_method_log_completed_at
    ON trz_method_log (completed_at);

CREATE INDEX IF NOT EXISTS idx_trz_method_log_status
    ON trz_method_log (execution_status, completed_at);
