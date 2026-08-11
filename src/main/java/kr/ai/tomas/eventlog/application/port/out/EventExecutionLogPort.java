package kr.ai.tomas.eventlog.application.port.out;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.eventlog.domain.EventExecutionLog;
import kr.ai.tomas.eventlog.application.command.PrepareEventTransactionCommand;

public interface EventExecutionLogPort {
	void saveOriginal(EventTrace trace);

	void saveTransaction(PrepareEventTransactionCommand command);

	void save(EventExecutionLog eventExecutionLog);
}
