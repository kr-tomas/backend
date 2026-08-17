package kr.ai.tomas.agent.domain.exception;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AgentErrorCode implements GlobalErrorCode {
	SESSION_NOT_FOUND("AGNT00001", "존재하지 않는 에이전트 세션입니다.");

	private final String code;
	private final String message;
}
