package kr.ai.tomas.agent.adapter.out.llm.claude;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.agent.adapter.out.llm.LlmApiExecutor;
import kr.ai.tomas.agent.adapter.out.llm.error.LlmErrorTranslator;
import kr.ai.tomas.agent.domain.exception.AgentErrorCode;
import kr.ai.tomas.agent.domain.exception.AgentException;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.result.LlmSettingResult;

@ExtendWith(MockitoExtension.class)
class ClaudeClientTest {
	private static final String BASE_URL = "https://api.anthropic.com";
	private static final String MODEL = "claude-sonnet-4-5";
	private static final String ANTHROPIC_VERSION = "2023-06-01";

	private ClaudeClient client;

	@Mock
	private RestTemplate restTemplate;
	@Mock
	private ClaudeProperties properties;
	@Mock
	private FindCustomerConfigurationUseCase findCustomerConfigurationUseCase;
	@Spy
	private LlmApiExecutor apiExecutor = new LlmApiExecutor(new LlmErrorTranslator());

	@BeforeEach
	void 테스트_환경을_구성한다() {
		client = new ClaudeClient(restTemplate, properties, apiExecutor, findCustomerConfigurationUseCase);
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
		when(findCustomerConfigurationUseCase.findLatestLlmSetting("CLAUDE"))
			.thenReturn(new LlmSettingResult(null, "CLAUDE", "api-key", MODEL));
		when(properties.getAnthropicVersion()).thenReturn(ANTHROPIC_VERSION);
	}

	@Test
	void 메시지_API를_호출해_응답을_반환한다() {
		/* given */
		final ClaudeChatResponse expected = new ClaudeChatResponse(List.of(new ClaudeChatResponse.Content("응답")));
		when(restTemplate.exchange(
			eq(BASE_URL + "/v1/messages"),
			eq(HttpMethod.POST),
			any(HttpEntity.class),
			eq(ClaudeChatResponse.class)
		)).thenReturn(ResponseEntity.ok(expected));

		/* when */
		final ClaudeChatResponse actual = client.generateReply(
			List.of(new ClaudeChatRequest.Message("user", "안녕")));

		/* then */
		assertThat(actual).isSameAs(expected);
		assertHeaders();
	}

	@Test
	void 호출이_실패하면_에이전트_예외로_변환한다() {
		/* given */
		when(restTemplate.exchange(
			anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(ClaudeChatResponse.class)
		)).thenThrow(HttpClientErrorException.create(HttpStatus.TOO_MANY_REQUESTS, "Too Many Requests", null, null, null));

		/* when */
		/* then */
		assertThatThrownBy(() -> client.generateReply(List.of(new ClaudeChatRequest.Message("user", "안녕"))))
			.isInstanceOf(AgentException.class)
			.extracting("code")
			.isEqualTo(AgentErrorCode.LLM_RATE_LIMIT_EXCEEDED.getCode());
	}

	private void assertHeaders() {
		final ArgumentCaptor<HttpEntity<?>> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);
		verify(restTemplate).exchange(
			anyString(), eq(HttpMethod.POST), entityCaptor.capture(), eq(ClaudeChatResponse.class));
		assertThat(entityCaptor.getValue().getHeaders().getFirst("x-api-key")).isEqualTo("api-key");
		assertThat(entityCaptor.getValue().getHeaders().getFirst("anthropic-version")).isEqualTo(ANTHROPIC_VERSION);
	}
}
