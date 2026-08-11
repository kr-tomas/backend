package kr.ai.tomas.eventlog.application.port.in;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.eventlog.application.command.RecordEventExecutionCommand;
import kr.ai.tomas.eventlog.application.command.PrepareEventTransactionCommand;

public interface RecordEventExecutionUseCase {
	void prepareOriginal(EventTrace trace);

	void prepareTransaction(PrepareEventTransactionCommand command);

	void recordSuccess(RecordEventExecutionCommand command);

	void recordFailure(RecordEventExecutionCommand command, Throwable throwable);
}
