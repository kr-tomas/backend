package kr.ai.tomas.eventlog.adapter.out.persistence.entity;

import java.util.ArrayList;
import java.util.List;

import jakarta.persistence.CascadeType;
import jakarta.persistence.Column;
import jakarta.persistence.EmbeddedId;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.OneToMany;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Entity
@Table(name = "org_event_log", schema = "EVLG")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrgEventLogEntity {
	@OneToMany(mappedBy = "originalEvent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
	private final List<TrzEventLogEntity> transactions = new ArrayList<>();
	@EmbeddedId
	private OrgEventLogId id;
	@Column(name = "service_code", nullable = false, columnDefinition = "CHAR(4)")
	private String serviceCode;
	@Column(name = "sequence_number", nullable = false, columnDefinition = "CHAR(2)")
	private String sequenceNumber;

	@Builder
	public OrgEventLogEntity(
		final OrgEventLogId id,
		final String serviceCode,
		final String sequenceNumber
	) {
		this.id = id;
		this.serviceCode = serviceCode;
		this.sequenceNumber = sequenceNumber;
	}

	/** 거래 이벤트를 원본 이벤트와 양방향으로 연결합니다. */
	public void addTransaction(final TrzEventLogEntity transaction) {
		transactions.add(transaction);
		transaction.attachTo(this);
	}
}
