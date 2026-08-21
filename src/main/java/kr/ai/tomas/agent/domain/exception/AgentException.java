package kr.ai.tomas.agent.domain.exception;

import kr.ai.tomas.common.exception.GlobalException;

public class AgentException extends GlobalException {
	public AgentException(final AgentErrorCode errorCode) {
		super(errorCode);
	}

	/**
	 * 에이전트 오류 코드와 원인 예외로 예외를 생성합니다.
	 *
	 * @param errorCode 에이전트 오류 코드
	 * @param cause 원인이 된 예외
	 */
	public AgentException(final AgentErrorCode errorCode, final Throwable cause) {
		super(errorCode);
		initCause(cause);
	}
}
