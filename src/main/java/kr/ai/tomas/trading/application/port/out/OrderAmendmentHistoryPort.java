package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.RecordOrderAmendmentCommand;

/** 주문 정정 요청과 결과 이력을 저장합니다. */
public interface OrderAmendmentHistoryPort {
	void prepare(RecordOrderAmendmentCommand.Prepare command);

	void complete(RecordOrderAmendmentCommand.Complete command);
}
