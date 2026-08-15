package kr.ai.tomas.trading.application.command;

import java.math.BigDecimal;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;

/** 주식 주문 취소 요청입니다. */
public record CancelStockOrderCommand(
	Broker broker,
	int accountSequence,
	String originalOrderId,
	BigDecimal quantity
) {
	public CancelStockOrderCommand {
		if (hasInvalidOrder(broker, accountSequence, originalOrderId) || hasInvalidQuantity(quantity)) {
			throw new TradingException(TradingErrorCode.ORDER_REQUEST_INVALID);
		}
	}

	private static boolean hasInvalidOrder(
		final Broker broker,
		final int accountSequence,
		final String originalOrderId
	) {
		return broker == null
			|| accountSequence < 1
			|| originalOrderId == null
			|| originalOrderId.isBlank();
	}

	private static boolean hasInvalidQuantity(final BigDecimal quantity) {
		return quantity != null && quantity.signum() <= 0;
	}
}
