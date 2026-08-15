package kr.ai.tomas.trading.application.port.in;

import kr.ai.tomas.trading.application.command.AmendStockOrderCommand;
import kr.ai.tomas.trading.application.result.StockOrderAmendmentResult;

/** 접수된 주식 주문을 정정합니다. */
public interface AmendStockOrderUseCase {
	StockOrderAmendmentResult amendOrder(AmendStockOrderCommand command);
}
