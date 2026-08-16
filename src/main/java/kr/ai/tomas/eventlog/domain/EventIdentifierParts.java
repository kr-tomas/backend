package kr.ai.tomas.eventlog.domain;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.persistence.ObjectId;
import lombok.Builder;

@Builder
public record EventIdentifierParts(
	String transactionDate,
	String transactionTime,
	String serviceCode,
	ObjectId id,
	String sequenceNumber
) {
	private static final int DATE_END = 8;
	private static final int TIME_END = 16;
	private static final int SERVICE_CODE_END = 20;
	private static final int OBJECT_ID_END = 56;

	/** EventId를 DB 정규화 컬럼 단위로 분리합니다. */
	public static EventIdentifierParts from(final EventId eventId) {
		final String value = eventId.value();
		return EventIdentifierParts.builder()
			.transactionDate(value.substring(0, DATE_END))
			.transactionTime(value.substring(DATE_END, TIME_END))
			.serviceCode(value.substring(TIME_END, SERVICE_CODE_END))
			.id(ObjectId.of(value.substring(SERVICE_CODE_END, OBJECT_ID_END)))
			.sequenceNumber(value.substring(OBJECT_ID_END))
			.build();
	}
}
