package kr.ai.tomas.trading.adapter.in.api.order;

import java.math.BigDecimal;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.trading.application.command.PlaceStockOrderCommand;
import kr.ai.tomas.trading.domain.ClientOrderId;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.OrderType;
import kr.ai.tomas.trading.domain.type.StockMarket;

public record PlaceStockOrderRequest(
	String broker,
	String accountNumber,
	int accountSequenceNumber,
	StockMarket market,
	String symbol,
	OrderSide side,
	OrderType orderType,
	BigDecimal quantity,
	BigDecimal price,
	Currency currency,
	String requestId
) {
	PlaceStockOrderCommand toCommand() {
		return new PlaceStockOrderCommand(Broker.from(broker), accountNumber, accountSequenceNumber,
			market, new Symbol(symbol), side, orderType, quantity, price, currency, new ClientOrderId(requestId));
	}
}
