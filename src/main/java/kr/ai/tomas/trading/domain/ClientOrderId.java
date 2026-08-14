package kr.ai.tomas.trading.domain;

import java.io.Serializable;
import java.time.Clock;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;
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
	private static final int RANDOM_LENGTH = 18;
	private static final Pattern PATTERN = Pattern.compile("[A-Za-z0-9_-]+");
	private static final DateTimeFormatter TIME_FORMAT = DateTimeFormatter.ofPattern("yyyyMMddHHmmss");

	public ClientOrderId {
		if (value == null || value.isBlank()
			|| value.length() > MAX_LENGTH
			|| !PATTERN.matcher(value).matches()) {
			throw new TradingException(TradingErrorCode.CLIENT_ORDER_ID_INVALID);
		}
	}

	/**
	 * 증권사 코드, 생성 시각, 난수로 멱등키를 생성합니다.
	 *
	 * @param broker 주문 대상 증권사
	 * @param clock 생성 시각을 얻기 위한 Clock
	 * @return 증권사 코드(4자) + 생성 시각(14자) + 난수(18자)로 구성된 멱등키
	 */
	public static ClientOrderId of(final Broker broker, final Clock clock) {
		final String timestamp = LocalDateTime.now(clock).format(TIME_FORMAT);
		final String random = UUID.randomUUID().toString().replace("-", "").substring(0, RANDOM_LENGTH);
		return new ClientOrderId(broker.code() + timestamp + random);
	}
}
