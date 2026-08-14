package kr.ai.tomas.trading.application.command;

import java.math.BigDecimal;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.OrderType;

/** 주식 주문 정정 요청입니다. */
public record AmendStockOrderCommand(
	Broker broker,
	int accountSequence,
	String originalOrderId,
	OrderType orderType,
	BigDecimal quantity,
	BigDecimal price
) {
	public AmendStockOrderCommand {
		if (hasInvalidOrder(broker, accountSequence, originalOrderId, orderType)
			|| hasNoChanges(quantity, price)
			|| hasInvalidQuantity(quantity)
			|| hasInvalidPrice(orderType, price)) {
			throw new TradingException(TradingErrorCode.ORDER_REQUEST_INVALID);
		}
	}

	private static boolean hasInvalidOrder(
		final Broker broker,
		final int accountSequence,
		final String originalOrderId,
		final OrderType orderType
	) {
		return broker == null
			|| accountSequence < 1
			|| originalOrderId == null
			|| originalOrderId.isBlank()
			|| orderType == null;
	}

	private static boolean hasNoChanges(final BigDecimal quantity, final BigDecimal price) {
		return quantity == null && price == null;
	}

	private static boolean hasInvalidQuantity(final BigDecimal quantity) {
		return quantity != null && quantity.signum() <= 0;
	}

	private static boolean hasInvalidPrice(final OrderType orderType, final BigDecimal price) {
		return isLimitOrderWithoutPrice(orderType, price) || isMarketOrderWithPrice(orderType, price);
	}

	private static boolean isLimitOrderWithoutPrice(final OrderType orderType, final BigDecimal price) {
		return orderType == OrderType.LIMIT && (price == null || price.signum() <= 0);
	}

	private static boolean isMarketOrderWithPrice(final OrderType orderType, final BigDecimal price) {
		return orderType == OrderType.MARKET && price != null;
	}
}
