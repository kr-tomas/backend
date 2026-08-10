package kr.ai.tomas.common.event;

import static kr.ai.tomas.common.event.exception.EventErrorCode.*;

import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import java.util.UUID;
import java.util.regex.Pattern;

import org.springframework.stereotype.Component;

import kr.ai.tomas.common.event.exception.EventException;
import lombok.RequiredArgsConstructor;

@Component
@RequiredArgsConstructor
public class EventIdGenerator {
	private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmssSS");
	private static final Pattern SERVICE_CODE_FORMAT = Pattern.compile("[A-Z]{4}");
	private static final String ORIGINAL_SEQUENCE = "00";

	private final Clock clock;

	/**
	 * 시간열, 서비스 코드, UUID 랜덤값과 00 순번으로 최초 이벤트 추적 ID를 생성합니다.
	 *
	 * @param serviceCode 이벤트 최초 발행 서비스의 4자리 코드
	 * @return 최초 이벤트 추적 정보
	 */
	public EventTrace generate(final String serviceCode) {
		final String normalizedServiceCode = normalizeServiceCode(serviceCode);
		final String timestamp = LocalDateTime.now(clock).format(TIME_FORMAT);
		final String randomValue = UUID.randomUUID().toString().replace("-", "");
		return EventTrace.original(new EventId(
			timestamp + normalizedServiceCode + randomValue + ORIGINAL_SEQUENCE));
	}

	/** 4자리 서비스 코드를 정규화하고 검증합니다. */
	private String normalizeServiceCode(final String serviceCode) {
		if (serviceCode == null) {
			throw new EventException(EVENT_SERVICE_CODE_REQUIRED);
		}
		final String normalized = serviceCode.trim().toUpperCase(Locale.ROOT);
		if (!SERVICE_CODE_FORMAT.matcher(normalized).matches()) {
			throw new EventException(EVENT_SERVICE_CODE_INVALID_FORMAT);
		}
		return normalized;
	}
}
