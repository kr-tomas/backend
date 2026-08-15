package kr.ai.tomas.trading.application.port.in;

import kr.ai.tomas.trading.application.command.FindStockOrderCommand;
import kr.ai.tomas.trading.application.result.StockOrderQueryResult;

/** 주식 주문 목록과 상세를 조회합니다. */
public interface FindStockOrderUseCase {
	StockOrderQueryResult.Orders findOrders(FindStockOrderCommand.Orders command);

	StockOrderQueryResult.Order findOrder(FindStockOrderCommand.Order command);
}
