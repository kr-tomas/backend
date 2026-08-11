package kr.ai.tomas.eventlog.domain;

import java.util.UUID;

import kr.ai.tomas.common.event.EventId;
import lombok.Builder;

@Builder
public record EventIdentifierParts(
	String transactionDate,
	String transactionTime,
	String serviceCode,
	UUID id,
	String sequenceNumber
) {
	private static final int DATE_END = 8;
	private static final int TIME_END = 16;
	private static final int SERVICE_CODE_END = 20;
	private static final int UUID_END = 52;

	/** EventId를 DB 정규화 컬럼 단위로 분리합니다. */
	public static EventIdentifierParts from(final EventId eventId) {
		final String value = eventId.value();
		return EventIdentifierParts.builder()
			.transactionDate(value.substring(0, DATE_END))
			.transactionTime(value.substring(DATE_END, TIME_END))
			.serviceCode(value.substring(TIME_END, SERVICE_CODE_END))
			.id(toUuid(value.substring(SERVICE_CODE_END, UUID_END)))
			.sequenceNumber(value.substring(UUID_END))
			.build();
	}

	/** 하이픈이 제거된 UUID 문자열을 UUID 값으로 변환합니다. */
	private static UUID toUuid(final String value) {
		return UUID.fromString("%s-%s-%s-%s-%s".formatted(
			value.substring(0, 8), value.substring(8, 12), value.substring(12, 16),
			value.substring(16, 20), value.substring(20)));
	}
}
