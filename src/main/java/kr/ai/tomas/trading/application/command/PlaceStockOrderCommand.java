package kr.ai.tomas.trading.application.command;

import java.math.BigDecimal;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;
import kr.ai.tomas.trading.domain.type.StockMarket;

/** 주식 주문 요청입니다. */
public record PlaceStockOrderCommand(
	Broker broker,
	String accountNumber,
	int accountSequence,
	StockMarket market,
	Symbol symbol,
	OrderSide side,
	OrderType orderType,
	BigDecimal quantity,
	BigDecimal price,
	Currency currency,
	ClientOrderId clientOrderId
) {
	public PlaceStockOrderCommand {
		if (broker == null || accountNumber == null || accountNumber.isBlank() || accountNumber.length() > 20
			|| accountSequence < 1 || market == null || symbol == null || side == null || orderType == null
			|| quantity == null || quantity.signum() <= 0 || currency == null) {
			throw new TradingException(TradingErrorCode.ORDER_REQUEST_INVALID);
		}
		if ((orderType == OrderType.LIMIT && (price == null || price.signum() <= 0))
			|| (orderType == OrderType.MARKET && price != null)) {
			throw new TradingException(TradingErrorCode.ORDER_REQUEST_INVALID);
		}
		final boolean koreanMarket = market == StockMarket.KOSPI || market == StockMarket.KOSDAQ
			|| market == StockMarket.KR_ETC;
		if ((koreanMarket && currency != Currency.KRW) || (!koreanMarket && currency != Currency.USD)) {
			throw new TradingException(TradingErrorCode.ORDER_REQUEST_INVALID);
		}
	}
}
