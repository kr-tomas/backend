package kr.ai.tomas.trading.adapter.in.api.order;

import java.time.LocalDate;

import kr.ai.tomas.trading.application.command.FindStockOrderCommand;
import kr.ai.tomas.trading.domain.Symbol;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.BrokerOrderStatus;
import kr.ai.tomas.trading.domain.type.OrderSide;
import kr.ai.tomas.trading.domain.type.StockMarket;

public record FindStockOrdersRequest(
	String broker,
	String accountNumber,
	int accountSequence,
	FindStockOrderCommand.OrderLifecycle status,
	String symbol,
	LocalDate from,
	LocalDate to,
	StockMarket market,
	OrderSide side,
	BrokerOrderStatus orderStatus,
	String cursor,
	int limit
) {
	FindStockOrderCommand.Orders toCommand() {
		return FindStockOrderCommand.Orders.builder()
			.broker(Broker.from(broker))
			.accountNumber(accountNumber)
			.accountSequence(accountSequence)
			.status(status)
			.symbol(symbol == null || symbol.isBlank() ? null : new Symbol(symbol))
			.from(from)
			.to(to)
			.market(market)
			.side(side)
			.orderStatus(orderStatus)
			.cursor(cursor)
			.limit(limit == 0 ? 20 : limit)
			.build();
	}
}
