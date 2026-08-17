package kr.ai.tomas.agent.domain.exception;

import kr.ai.tomas.common.exception.GlobalException;

public class AgentException extends GlobalException {
	public AgentException(final AgentErrorCode errorCode) {
		super(errorCode);
	}
}
