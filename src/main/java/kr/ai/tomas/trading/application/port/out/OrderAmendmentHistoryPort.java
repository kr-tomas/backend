package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.RecordOrderHistoryCommand;

/** 주문과 일대일로 연결된 정정 이력을 저장합니다. */
public interface OrderAmendmentHistoryPort {
	void prepare(RecordOrderHistoryCommand.PrepareAmendment command);

	void complete(RecordOrderHistoryCommand.CompleteAmendment command);
}
