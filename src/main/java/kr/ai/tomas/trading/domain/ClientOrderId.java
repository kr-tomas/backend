package kr.ai.tomas.trading.domain;

import java.util.UUID;
import java.util.regex.Pattern;

import kr.ai.tomas.common.persistence.CompactUuid;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;

/** 서버가 증권사 코드와 원거래 이벤트 ID로 생성하는 주문 중복 방지용 멱등키입니다. */
public record ClientOrderId(String value) {
	private static final int MAX_LENGTH = 36;
	private static final Pattern PATTERN = Pattern.compile("[A-Za-z0-9_-]+");

	public ClientOrderId {
		if (value == null || value.isBlank()
			|| value.length() > MAX_LENGTH
			|| !PATTERN.matcher(value).matches()) {
			throw new TradingException(TradingErrorCode.CLIENT_ORDER_ID_INVALID);
		}
	}

	/**
	 * 증권사 코드와 원거래 이벤트 ID로 멱등키를 생성합니다.
	 *
	 * @param broker 주문 대상 증권사
	 * @param orgEventId 원거래 이벤트 ID
	 * @return 증권사 코드(4자) + 하이픈 없는 원거래 이벤트 ID(32자)로 구성된 멱등키
	 */
	public static ClientOrderId of(final Broker broker, final UUID orgEventId) {
		return new ClientOrderId(broker.code() + CompactUuid.compact(orgEventId));
	}
}
