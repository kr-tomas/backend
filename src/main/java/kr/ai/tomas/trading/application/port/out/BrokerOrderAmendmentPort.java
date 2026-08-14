package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.BrokerOrderAmendmentCommand;
import kr.ai.tomas.trading.application.result.BrokerOrderAmendmentResult;
import kr.ai.tomas.trading.application.result.BrokerOrderDetails;

/** 증권사에 주식 주문 정정을 요청합니다. */
public interface BrokerOrderAmendmentPort {
	BrokerOrderDetails findOrder(int accountSequence, String originalOrderId);

	BrokerOrderAmendmentResult amendOrder(BrokerOrderAmendmentCommand command);
}
