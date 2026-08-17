package kr.ai.tomas.agent.adapter.out.llm.error;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientException;

import kr.ai.tomas.agent.domain.exception.AgentErrorCode;
import kr.ai.tomas.agent.domain.exception.AgentException;

class LlmErrorTranslatorTest {
	private final LlmErrorTranslator llmErrorTranslator = new LlmErrorTranslator();

	@ParameterizedTest
	@CsvSource({
		"401,LLM_AUTHENTICATION_FAILED",
		"403,LLM_AUTHENTICATION_FAILED",
		"429,LLM_RATE_LIMIT_EXCEEDED",
		"400,LLM_REQUEST_REJECTED",
		"422,LLM_REQUEST_REJECTED",
		"404,LLM_CALL_FAILED",
		"500,LLM_CALL_FAILED"
	})
	void HTTP_상태_코드에_맞는_에이전트_오류로_변환한다(final int statusCode, final AgentErrorCode expected) {
		/* given */
		final HttpStatus status = HttpStatus.valueOf(statusCode);
		final RestClientException exception = status.is5xxServerError()
			? HttpServerErrorException.create(status, status.getReasonPhrase(), null, new byte[0], null)
			: HttpClientErrorException.create(status, status.getReasonPhrase(), null, new byte[0], null);

		/* when */
		final AgentException actual = llmErrorTranslator.translate(exception);

		/* then */
		assertThat(actual.getCode()).isEqualTo(expected.getCode());
		assertThat(actual).hasCause(exception);
	}

	@Test
	void 응답을_받지_못한_호출_실패는_LLM_호출_실패로_변환한다() {
		/* given */
		final ResourceAccessException exception = new ResourceAccessException("connection timed out");

		/* when */
		final AgentException actual = llmErrorTranslator.translate(exception);

		/* then */
		assertThat(actual.getCode()).isEqualTo(AgentErrorCode.LLM_CALL_FAILED.getCode());
		assertThat(actual).hasCause(exception);
	}
}
