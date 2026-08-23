package kr.ai.tomas.common.event;

import static kr.ai.tomas.common.event.exception.EventErrorCode.*;

import java.util.Arrays;
import java.util.Locale;

import kr.ai.tomas.common.event.exception.EventException;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum EventServiceCode {
	TRADING("TRAD"),
	REPORTING("REPT"),
	ANALYSIS("ANLY"),
	EXCHANGE("EXCH"),
	NOTIFICATION("NOTI"),
	ACCOUNT("ACCT"),
	AGENT("AGNT"),
	CUSTOMER("CUST"),
	EVENT_PUBLISHER("EVPB"),
	EVENT_LOG("EVLG");

	private final String code;

	/**
	 * 문자열 서비스 코드를 이벤트 서비스 코드로 변환합니다.
	 *
	 * @param value 변환할 서비스 코드
	 * @return 이벤트 서비스 코드
	 */
	public static EventServiceCode from(final String value) {
		if (value == null || value.isBlank()) {
			throw new EventException(EVENT_SERVICE_CODE_REQUIRED);
		}
		final String normalized = value.trim().toUpperCase(Locale.ROOT);
		return Arrays.stream(values())
			.filter(serviceCode -> serviceCode.code.equals(normalized))
			.findFirst()
			.orElseThrow(() -> new EventException(EVENT_SERVICE_CODE_INVALID_FORMAT));
	}
}
