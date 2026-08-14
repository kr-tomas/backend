package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.BrokerOrderCommand;
import kr.ai.tomas.trading.application.result.BrokerOrderResult;

/** 증권사에 주식 주문을 전달합니다. */
public interface BrokerOrderPort {
	BrokerOrderResult placeOrder(BrokerOrderCommand command);
}
