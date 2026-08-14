package kr.ai.tomas.trading.application.command;

import java.math.BigDecimal;

import kr.ai.tomas.common.currency.Currency;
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
	Currency currency
) {
	public PlaceStockOrderCommand {
		if (hasInvalidBroker(broker)
			|| hasInvalidAccount(accountNumber, accountSequence)
			|| hasInvalidStock(market, symbol)
			|| hasInvalidOrder(side, orderType)
			|| hasInvalidQuantity(quantity)
			|| currency == null) {
			throw new TradingException(TradingErrorCode.ORDER_REQUEST_INVALID);
		}
		if (hasInvalidPrice(orderType, price)) {
			throw new TradingException(TradingErrorCode.ORDER_REQUEST_INVALID);
		}
		if (hasInvalidCurrency(market, currency)) {
			throw new TradingException(TradingErrorCode.ORDER_REQUEST_INVALID);
		}
	}

	/** 증권사 정보가 주문에 사용할 수 없는지 확인합니다. */
	private static boolean hasInvalidBroker(final Broker broker) {
		return broker == null;
	}

	/** 계좌번호와 계좌 일련번호가 주문에 사용할 수 없는지 확인합니다. */
	private static boolean hasInvalidAccount(final String accountNumber, final int accountSequence) {
		return accountNumber == null
			|| accountNumber.isBlank()
			|| accountNumber.length() > 20
			|| accountSequence < 1;
	}

	/** 시장과 종목 정보가 누락되었는지 확인합니다. */
	private static boolean hasInvalidStock(final StockMarket market, final Symbol symbol) {
		return market == null || symbol == null;
	}

	/** 주문 방향과 주문 유형이 누락되었는지 확인합니다. */
	private static boolean hasInvalidOrder(final OrderSide side, final OrderType orderType) {
		return side == null || orderType == null;
	}

	/** 주문 수량이 양수가 아닌지 확인합니다. */
	private static boolean hasInvalidQuantity(final BigDecimal quantity) {
		return quantity == null || quantity.signum() <= 0;
	}

	/** 주문 유형과 가격 조합이 유효하지 않은지 확인합니다. */
	private static boolean hasInvalidPrice(final OrderType orderType, final BigDecimal price) {
		return isInvalidLimitPrice(orderType, price) || isInvalidMarketPrice(orderType, price);
	}

	/** 지정가 주문의 가격이 누락되거나 양수가 아닌지 확인합니다. */
	private static boolean isInvalidLimitPrice(final OrderType orderType, final BigDecimal price) {
		return orderType == OrderType.LIMIT && (price == null || price.signum() <= 0);
	}

	/** 시장가 주문에 불필요한 가격이 지정되었는지 확인합니다. */
	private static boolean isInvalidMarketPrice(final OrderType orderType, final BigDecimal price) {
		return orderType == OrderType.MARKET && price != null;
	}

	/** 시장과 통화 조합이 유효하지 않은지 확인합니다. */
	private static boolean hasInvalidCurrency(final StockMarket market, final Currency currency) {
		return isKoreanMarket(market) ? currency != Currency.KRW : currency != Currency.USD;
	}

	/** 국내 시장인지 확인합니다. */
	private static boolean isKoreanMarket(final StockMarket market) {
		return market == StockMarket.KOSPI || market == StockMarket.KOSDAQ || market == StockMarket.KR_ETC;
	}
}
