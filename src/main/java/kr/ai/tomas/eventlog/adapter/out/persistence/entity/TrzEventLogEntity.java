package kr.ai.tomas.eventlog.adapter.out.persistence.entity;

import java.time.Instant;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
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
import kr.ai.tomas.eventlog.domain.EventExecutionStatus;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "trz_event_log")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TrzEventLogEntity {
	@EmbeddedId
	private TrzEventLogId id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumns({
		@JoinColumn(name = "org_event_id", referencedColumnName = "org_event_id", nullable = false),
		@JoinColumn(name = "org_tr_dt", referencedColumnName = "tr_dt", nullable = false),
		@JoinColumn(name = "org_tr_tm", referencedColumnName = "tr_tm", nullable = false)
	})
	private OrgEventLogEntity originalEvent;

	@Column(name = "trz_service_code", nullable = false, columnDefinition = "CHAR(4)")
	private String transactionServiceCode;

	@Column(name = "service_code", nullable = false, columnDefinition = "CHAR(4)")
	private String serviceCode;

	@Column(name = "event_name", nullable = false, length = 150)
	private String eventName;

	@Column(name = "method_signature", nullable = false, length = 500)
	private String methodSignature;

	@Enumerated(EnumType.STRING)
	@Column(name = "execution_status", nullable = false, length = 10)
	private EventExecutionStatus status;

	@Column(name = "started_at", nullable = false)
	private Instant startedAt;

	@Column(name = "completed_at", nullable = false)
	private Instant completedAt;

	@Column(name = "elapsed_ms", nullable = false)
	private long elapsedMilliseconds;

	@OneToOne(mappedBy = "transaction", cascade = CascadeType.ALL, orphanRemoval = true, fetch = FetchType.LAZY)
	private ErrorTrzLogEntity error;

	@Builder
	public TrzEventLogEntity(
		final TrzEventLogId id,
		final String transactionServiceCode,
		final String serviceCode,
		final String eventName,
		final String methodSignature,
		final EventExecutionStatus status,
		final Instant startedAt,
		final Instant completedAt,
		final long elapsedMilliseconds
	) {
		this.id = id;
		this.transactionServiceCode = transactionServiceCode;
		this.serviceCode = serviceCode;
		this.eventName = eventName;
		this.methodSignature = methodSignature;
		this.status = status;
		this.startedAt = startedAt;
		this.completedAt = completedAt;
		this.elapsedMilliseconds = elapsedMilliseconds;
	}

	/** 원본 이벤트를 연결합니다. */
	void attachTo(final OrgEventLogEntity originalEvent) {
		this.originalEvent = originalEvent;
	}

	/** 오류 상세를 거래 이벤트와 양방향으로 연결합니다. */
	public void attachError(final ErrorTrzLogEntity error) {
		this.error = error;
		error.attachTo(this);
	}
}
