package kr.ai.tomas.agent.domain.type;

import java.util.Locale;

import kr.ai.tomas.agent.domain.exception.AgentErrorCode;
import kr.ai.tomas.agent.domain.exception.AgentException;

/** 에이전트가 질의할 수 있는 LLM 프로바이더입니다. */
public enum LlmProvider {
	CHATGPT,
	CLAUDE,
	GEMINI;

	/**
	 * 프로바이더 코드를 대문자로 정규화하여 프로바이더를 조회합니다.
	 *
	 * @param code 프로바이더 코드
	 * @return 정규화된 프로바이더
	 * @throws AgentException 지원하지 않는 프로바이더 코드인 경우
	 */
	public static LlmProvider from(final String code) {
		if (code == null || code.isBlank()) {
			throw new AgentException(AgentErrorCode.UNSUPPORTED_LLM_PROVIDER);
		}

		try {
			return LlmProvider.valueOf(code.trim().toUpperCase(Locale.ROOT));
		} catch (final IllegalArgumentException exception) {
			throw new AgentException(AgentErrorCode.UNSUPPORTED_LLM_PROVIDER);
		}
	}
}