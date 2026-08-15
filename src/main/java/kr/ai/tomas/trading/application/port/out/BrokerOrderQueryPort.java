package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.FindStockOrderCommand;
import kr.ai.tomas.trading.application.result.BrokerOrderQueryResult;

/** 증권사 주문 목록과 상세를 조회합니다. */
public interface BrokerOrderQueryPort {
	BrokerOrderQueryResult.Orders findOrders(FindStockOrderCommand.Orders command);

	BrokerOrderQueryResult.Order findOrder(FindStockOrderCommand.Order command);
}
