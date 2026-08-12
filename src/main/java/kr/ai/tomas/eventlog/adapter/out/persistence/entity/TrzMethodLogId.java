package kr.ai.tomas.eventlog.adapter.out.persistence.entity;

import java.io.Serializable;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import kr.ai.tomas.common.persistence.UuidWithoutHyphenConverter;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TrzMethodLogId implements Serializable {
	@Convert(converter = UuidWithoutHyphenConverter.class)
	@Column(name = "trz_event_id", nullable = false, columnDefinition = "CHAR(32)")
	private UUID transactionEventId;
	@Column(name = "trz_tr_dt", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionDate;
	@Column(name = "trz_tr_tm", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionTime;
	@Column(name = "sequence_number", nullable = false, columnDefinition = "CHAR(2)")
	private String sequenceNumber;
	@Column(name = "method_sequence_number", nullable = false, columnDefinition = "CHAR(2)")
	private String methodSequenceNumber;

	@Builder
	public TrzMethodLogId(
		final UUID transactionEventId,
		final String transactionDate,
		final String transactionTime,
		final String sequenceNumber,
		final String methodSequenceNumber
	) {
		this.transactionEventId = transactionEventId;
		this.transactionDate = transactionDate;
		this.transactionTime = transactionTime;
		this.sequenceNumber = sequenceNumber;
		this.methodSequenceNumber = methodSequenceNumber;
	}
}
