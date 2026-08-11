package kr.ai.tomas.common.event;

import static kr.ai.tomas.common.event.exception.EventErrorCode.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

import org.springframework.stereotype.Component;

import kr.ai.tomas.common.event.exception.EventException;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class EventIdGenerator {
	private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSS");
	private static final String ORIGINAL_SEQUENCE = "00";

	private final Clock clock;

	/**
	 * 시간열, 서비스 코드, UUID 랜덤값으로 00 원거래 ID와 01 최초 트랜잭션 ID를 생성합니다.
	 *
	 * @param serviceCode 이벤트 최초 발행 서비스 코드
	 * @return 최초 이벤트 추적 정보
	 */
	public EventTrace generate(final EventServiceCode serviceCode) {
		if (serviceCode == null) {
			throw new EventException(EVENT_SERVICE_CODE_REQUIRED);
		}
		final String timestamp = LocalDateTime.now(clock).format(TIME_FORMAT);
		final String randomValue = UUID.randomUUID().toString().replace("-", "");
		return EventTrace.original(new EventId(
			timestamp + serviceCode.getCode() + randomValue + ORIGINAL_SEQUENCE));
	}
}
