package kr.ai.tomas.trading.domain;

import java.io.Serializable;
import java.util.regex.Pattern;

import jakarta.persistence.Column;
import jakarta.persistence.Embeddable;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;

/** 서버가 증권사 코드, 생성 시각, 난수로 생성하는 주문 중복 방지용 멱등키입니다. */
@Embeddable
public record ClientOrderId(
	@Column(name = "client_order_id", nullable = false, length = 36)
	String value
) implements Serializable {
	private static final int MAX_LENGTH = 36;
	private static final Pattern PATTERN = Pattern.compile("[A-Za-z0-9_-]+");

	public ClientOrderId {
		if (hasInvalidValue(value)) {
			throw new TradingException(TradingErrorCode.CLIENT_ORDER_ID_INVALID);
		}
	}

	private static boolean hasInvalidValue(final String value) {
		return value == null
			|| value.isBlank()
			|| value.length() > MAX_LENGTH
			|| !PATTERN.matcher(value).matches();
	}
}
