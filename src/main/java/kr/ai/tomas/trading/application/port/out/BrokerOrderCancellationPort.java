package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.BrokerOrderCancellationCommand;
import kr.ai.tomas.trading.application.result.BrokerOrderCancellationResult;
import kr.ai.tomas.trading.application.result.BrokerOrderDetails;

/** 증권사에 주식 주문 취소를 요청합니다. */
public interface BrokerOrderCancellationPort {
	BrokerOrderDetails findOrder(int accountSequence, String originalOrderId);

	BrokerOrderCancellationResult cancelOrder(BrokerOrderCancellationCommand command);
}
