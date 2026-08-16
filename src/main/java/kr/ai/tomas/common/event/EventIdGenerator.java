package kr.ai.tomas.common.event;

import static kr.ai.tomas.common.event.exception.EventErrorCode.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

import org.springframework.stereotype.Component;

import kr.ai.tomas.common.event.exception.EventException;
import kr.ai.tomas.common.persistence.ObjectIdGenerator;
import kr.ai.tomas.common.persistence.TimestampMode;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class EventIdGenerator {
	private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSS");
	private static final String ORIGINAL_SEQUENCE = "00";
	private static final String TRACE_CATEGORY_CODE = "TRAC";

	private final Clock clock;
	private final ObjectIdGenerator objectIdGenerator;

	/**
	 * 시간열, 서비스 코드, ObjectId 랜덤값으로 00 원거래 ID와 01 최초 트랜잭션 ID를 생성합니다.
	 *
	 * @param serviceCode 이벤트 최초 발행 서비스 코드
	 * @return 최초 이벤트 추적 정보
	 */
	public EventTrace generate(final EventServiceCode serviceCode) {
		if (serviceCode == null) {
			throw new EventException(EVENT_SERVICE_CODE_REQUIRED);
		}
		final String timestamp = LocalDateTime.now(clock).format(TIME_FORMAT);
		final String objectId = objectIdGenerator.generate(
			serviceCode.getCode(), TRACE_CATEGORY_CODE, TimestampMode.HIDDEN).value();
		return EventTrace.original(new EventId(
			timestamp + serviceCode.getCode() + objectId + ORIGINAL_SEQUENCE));
	}
}
