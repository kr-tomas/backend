package kr.ai.tomas.notification.adapter.out.persistence.entity;

import java.io.Serializable;

import jakarta.persistence.Column;
import jakarta.persistence.Convert;
import jakarta.persistence.Embeddable;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.persistence.ObjectIdConverter;
import lombok.AccessLevel;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.EqualsAndHashCode;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** ORG_EVENT_LOG와 동일한 원거래 ObjectId·일자·시간 복합키입니다. */
@Getter
@Builder
@Embeddable
@EqualsAndHashCode
@NoArgsConstructor(access = AccessLevel.PROTECTED)
@AllArgsConstructor
public class EmailDeliveryHistoryId implements Serializable {
	@Convert(converter = ObjectIdConverter.class)
	@Column(name = "org_event_id", nullable = false, columnDefinition = "CHAR(36)")
	private ObjectId originalEventId;
	@Column(name = "tr_dt", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionDate;
	@Column(name = "tr_tm", nullable = false, columnDefinition = "CHAR(8)")
	private String transactionTime;
}
