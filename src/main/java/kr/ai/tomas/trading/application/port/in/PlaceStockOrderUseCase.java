package kr.ai.tomas.trading.application.port.in;

import kr.ai.tomas.trading.application.command.PlaceStockOrderCommand;
import kr.ai.tomas.trading.application.result.StockOrderResult;

/** 주식 주문을 접수합니다. */
public interface PlaceStockOrderUseCase {
	StockOrderResult placeOrder(PlaceStockOrderCommand command);
}
