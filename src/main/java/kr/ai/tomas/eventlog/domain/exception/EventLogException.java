package kr.ai.tomas.eventlog.domain.exception;

import kr.ai.tomas.common.execption.GlobalException;

public class EventLogException extends GlobalException {
	public EventLogException(final EventLogErrorCode errorCode) {
		super(errorCode);
	}
}
