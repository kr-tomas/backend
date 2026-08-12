package kr.ai.tomas.eventlog.adapter.out.persistence.entity;

import java.time.Instant;
import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.JoinColumns;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "trz_event_log", schema = "EVLG")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TrzEventLogEntity {
	@OneToMany(mappedBy = "transaction", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private final List<TrzMethodLogEntity> methods = new ArrayList<>();

	@EmbeddedId
	private TrzEventLogId id;

	@ManyToOne(fetch = FetchType.LAZY, optional = false)
	@JoinColumns({
		@JoinColumn(name = "org_event_id", referencedColumnName = "org_event_id", nullable = false,
			columnDefinition = "CHAR(32)"),
		@JoinColumn(name = "org_tr_dt", referencedColumnName = "tr_dt", nullable = false),
		@JoinColumn(name = "org_tr_tm", referencedColumnName = "tr_tm", nullable = false)
	})
	private OrgEventLogEntity originalEvent;

	@Column(name = "trz_service_code", nullable = false, columnDefinition = "CHAR(4)")
	private String transactionServiceCode;

	@Column(name = "handler_service_code", nullable = false, columnDefinition = "CHAR(4)")
	private String serviceCode;

	@Column(name = "event_name", nullable = false, length = 150)
	private String eventName;

	@Column(name = "started_at", nullable = false)
	private Instant startedAt;

	@Builder
	public TrzEventLogEntity(
		final TrzEventLogId id,
		final String transactionServiceCode,
		final String serviceCode,
		final String eventName,
		final Instant startedAt
	) {
		this.id = id;
		this.transactionServiceCode = transactionServiceCode;
		this.serviceCode = serviceCode;
		this.eventName = eventName;
		this.startedAt = startedAt;
	}

	/** 원본 이벤트를 연결합니다. */
	void attachTo(final OrgEventLogEntity originalEvent) {
		this.originalEvent = originalEvent;
	}

	/** 메서드 실행을 거래 이벤트와 양방향으로 연결합니다. */
	public void addMethod(final TrzMethodLogEntity method) {
		methods.add(method);
		method.attachTo(this);
	}
}
