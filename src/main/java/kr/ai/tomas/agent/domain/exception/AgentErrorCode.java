package kr.ai.tomas.agent.domain.exception;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@Getter
@AllArgsConstructor
public enum AgentErrorCode implements GlobalErrorCode {
	SESSION_NOT_FOUND("AGNT00001", "존재하지 않는 에이전트 세션입니다."),
	UNSUPPORTED_LLM_PROVIDER("AGNT00002", "지원하지 않는 LLM 프로바이더입니다."),
	LLM_AUTHENTICATION_FAILED("AGNT00003", "LLM API 인증에 실패했습니다."),
	LLM_RATE_LIMIT_EXCEEDED("AGNT00004", "LLM API 호출 한도를 초과했습니다."),
	LLM_REQUEST_REJECTED("AGNT00005", "LLM API가 요청을 거부했습니다."),
	LLM_CALL_FAILED("AGNT00006", "LLM API 호출에 실패했습니다."),
	LLM_RESPONSE_EMPTY("AGNT00007", "LLM 응답이 비어 있습니다.");

	private final String code;
	private final String message;
}
