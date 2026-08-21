package kr.ai.tomas.agent.adapter.out.llm.error;

import static kr.ai.tomas.agent.domain.exception.AgentErrorCode.*;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import kr.ai.tomas.agent.domain.exception.AgentErrorCode;
import kr.ai.tomas.agent.domain.exception.AgentException;

/** LLM 프로바이더 호출 실패를 HTTP 상태 코드 기준으로 {@link AgentException}으로 변환합니다. */
@Component
public class LlmErrorTranslator {
	/**
	 * LLM 프로바이더 호출 실패 예외를 에이전트 예외로 변환합니다.
	 *
	 * @param exception LLM 프로바이더 호출에서 발생한 예외
	 * @return 원인 예외를 보존한 에이전트 예외
	 */
	public AgentException translate(final RestClientException exception) {
		if (exception instanceof RestClientResponseException responseException) {
			return new AgentException(resolveErrorCode(responseException.getStatusCode().value()), exception);
		}
		return new AgentException(LLM_CALL_FAILED, exception);
	}

	private AgentErrorCode resolveErrorCode(final int statusCode) {
		return switch (statusCode) {
			case 401, 403 -> LLM_AUTHENTICATION_FAILED;
			case 429 -> LLM_RATE_LIMIT_EXCEEDED;
			case 400, 422 -> LLM_REQUEST_REJECTED;
			default -> LLM_CALL_FAILED;
		};
	}
}
