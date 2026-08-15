package kr.ai.tomas.trading.application.port.out;

import kr.ai.tomas.trading.application.command.RecordOrderHistoryCommand;

/** 주문과 일대일로 연결된 취소 이력을 저장합니다. */
public interface OrderCancellationHistoryPort {
	void prepare(RecordOrderHistoryCommand.PrepareCancellation command);

	void complete(RecordOrderHistoryCommand.CompleteCancellation command);
}
