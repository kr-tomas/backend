package kr.ai.tomas.trading.application.port.in;

import kr.ai.tomas.trading.application.command.CancelStockOrderCommand;
import kr.ai.tomas.trading.application.result.StockOrderCancellationResult;

/** 주식 주문 취소를 요청합니다. */
public interface CancelStockOrderUseCase {
	StockOrderCancellationResult cancelOrder(CancelStockOrderCommand command);
}
