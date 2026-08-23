package kr.ai.tomas.eventlog.adapter.out.persistence.entity;

import java.time.Instant;
import java.util.UUID;

import org.hibernate.annotations.JdbcTypeCode;
import org.hibernate.type.SqlTypes;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import kr.ai.tomas.common.persistence.UuidWithoutHyphenConverter;
import kr.ai.tomas.eventlog.domain.EventExecutionStatus;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "trz_method_log", schema = "EVLG")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TrzMethodLogEntity {
	@EmbeddedId
	private TrzMethodLogId id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumns({
		@JoinColumn(name = "trz_event_id", referencedColumnName = "trz_event_id", insertable = false,
			updatable = false, columnDefinition = "CHAR(36)"),
		@JoinColumn(name = "trz_tr_dt", referencedColumnName = "trz_tr_dt", insertable = false,
			updatable = false),
		@JoinColumn(name = "trz_tr_tm", referencedColumnName = "trz_tr_tm", insertable = false,
			updatable = false),
		@JoinColumn(name = "sequence_number", referencedColumnName = "sequence_number", insertable = false,
			updatable = false)
	})
	private TrzEventLogEntity transaction;

	@Column(name = "service_code", nullable = false, columnDefinition = "CHAR(4)")
	private String serviceCode;
	@Column(name = "method_signature", nullable = false, length = 500)
	private String methodSignature;
	@Convert(converter = UuidWithoutHyphenConverter.class)
	@Column(name = "span_id", nullable = false, columnDefinition = "CHAR(32)")
	private UUID spanId;
	@Convert(converter = UuidWithoutHyphenConverter.class)
	@Column(name = "parent_span_id", columnDefinition = "CHAR(32)")
	private UUID parentSpanId;
	@Column(name = "retry_attempt", nullable = false)
	private int retryAttempt;
	@Enumerated(EnumType.STRING)
	@JdbcTypeCode(SqlTypes.VARCHAR)
	@Column(name = "execution_status", nullable = false, length = 10)
	private EventExecutionStatus status;
	@Column(name = "started_at", nullable = false)
	private Instant startedAt;
	@Column(name = "completed_at", nullable = false)
	private Instant completedAt;
	@Column(name = "elapsed_ms", nullable = false)
	private long elapsedMilliseconds;

	@OneToOne(mappedBy = "method", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	private ErrorTrzLogEntity error;

	@Builder
	public TrzMethodLogEntity(
		final TrzMethodLogId id,
		final String serviceCode,
		final String methodSignature,
		final UUID spanId,
		final UUID parentSpanId,
		final int retryAttempt,
		final EventExecutionStatus status,
		final Instant startedAt,
		final Instant completedAt,
		final long elapsedMilliseconds
	) {
		this.id = id;
		this.serviceCode = serviceCode;
		this.methodSignature = methodSignature;
		this.spanId = spanId;
		this.parentSpanId = parentSpanId;
		this.retryAttempt = retryAttempt;
		this.status = status;
		this.startedAt = startedAt;
		this.completedAt = completedAt;
		this.elapsedMilliseconds = elapsedMilliseconds;
	}

	void attachTo(final TrzEventLogEntity transaction) {
		this.transaction = transaction;
	}

	public void attachError(final ErrorTrzLogEntity error) {
		this.error = error;
		error.attachTo(this);
	}
}
