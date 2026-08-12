package kr.ai.tomas.email.adapter.out.persistence.entity;

import java.io.Serializable;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import kr.ai.tomas.common.persistence.UuidWithoutHyphenConverter;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** ORG_EVENT_LOG와 동일한 원거래 UUID·일자·시간 복합키입니다. */
@Getter
@Builder
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EmailDeliveryHistoryId implements Serializable {
	@Convert(converter = UuidWithoutHyphenConverter.class)
	@Column(name = "org_event_id", nullable = false, columnDefinition = "CHAR(32)")
	private UUID originalEventId;
	@Column(name = "tr_dt", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionDate;
	@Column(name = "tr_tm", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionTime;
}
