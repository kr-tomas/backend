package kr.ai.tomas.eventlog.application.port.out;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.eventlog.domain.EventExecutionLog;

public interface EventExecutionLogPort {
	void saveOriginal(EventTrace trace);

	void save(EventExecutionLog eventExecutionLog);
}
