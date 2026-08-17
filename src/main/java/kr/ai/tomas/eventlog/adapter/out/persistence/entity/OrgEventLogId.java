package kr.ai.tomas.eventlog.adapter.out.persistence.entity;

import java.io.Serial;
import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.persistence.ObjectIdConverter;
import lombok.AccessLevel;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

@Getter
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class OrgEventLogId implements Serializable {
	@Serial
	private static final long serialVersionUID = 8356167582563080733L;

	@Convert(converter = ObjectIdConverter.class)
	@Column(name = "org_event_id", nullable = false, columnDefinition = "CHAR(36)")
	private ObjectId orgEventId;

	@Column(name = "tr_dt", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionDate;

	@Column(name = "tr_tm", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionTime;

	@Builder
	public OrgEventLogId(
		final ObjectId orgEventId,
		final String transactionDate,
		final String transactionTime
	) {
		this.orgEventId = orgEventId;
		this.transactionDate = transactionDate;
		this.transactionTime = transactionTime;
	}
}
