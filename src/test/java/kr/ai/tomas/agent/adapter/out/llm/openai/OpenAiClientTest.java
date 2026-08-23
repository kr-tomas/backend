package kr.ai.tomas.agent.adapter.out.llm.openai;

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
class OpenAiClientTest {
	private static final String BASE_URL = "https://api.openai.com";
	private static final String MODEL = "gpt-4o-mini";

	private OpenAiClient client;

	@Mock
	private RestTemplate restTemplate;
	@Mock
	private OpenAiProperties properties;
	@Mock
	private FindCustomerConfigurationUseCase findCustomerConfigurationUseCase;
	@Spy
	private LlmApiExecutor apiExecutor = new LlmApiExecutor(new LlmErrorTranslator());

	@BeforeEach
	void 테스트_환경을_구성한다() {
		client = new OpenAiClient(restTemplate, properties, apiExecutor, findCustomerConfigurationUseCase);
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
		when(findCustomerConfigurationUseCase.findLatestLlmSetting("CHATGPT"))
			.thenReturn(new LlmSettingResult(null, "CHATGPT", "api-key", MODEL));
	}

	@Test
	void 채팅_완성_API를_호출해_응답을_반환한다() {
		/* given */
		final OpenAiChatResponse expected = new OpenAiChatResponse(
			List.of(new OpenAiChatResponse.Choice(new OpenAiChatResponse.Message("응답"))));
		when(restTemplate.exchange(
			eq(BASE_URL + "/v1/chat/completions"),
			eq(HttpMethod.POST),
			any(HttpEntity.class),
			eq(OpenAiChatResponse.class)
		)).thenReturn(ResponseEntity.ok(expected));

		/* when */
		final OpenAiChatResponse actual = client.generateReply(
			List.of(new OpenAiChatRequest.Message("user", "안녕")));

		/* then */
		assertThat(actual).isSameAs(expected);
		assertAuthorizationHeader();
	}

	@Test
	void 호출이_실패하면_에이전트_예외로_변환한다() {
		/* given */
		when(restTemplate.exchange(
			anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(OpenAiChatResponse.class)
		)).thenThrow(HttpClientErrorException.create(HttpStatus.UNAUTHORIZED, "Unauthorized", null, null, null));

		/* when */
		/* then */
		assertThatThrownBy(() -> client.generateReply(List.of(new OpenAiChatRequest.Message("user", "안녕"))))
			.isInstanceOf(AgentException.class)
			.extracting("code")
			.isEqualTo(AgentErrorCode.LLM_AUTHENTICATION_FAILED.getCode());
	}

	private void assertAuthorizationHeader() {
		final ArgumentCaptor<HttpEntity<?>> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);
		verify(restTemplate).exchange(
			anyString(), eq(HttpMethod.POST), entityCaptor.capture(), eq(OpenAiChatResponse.class));
		assertThat(entityCaptor.getValue().getHeaders().getFirst("Authorization")).isEqualTo("Bearer api-key");
	}
}
