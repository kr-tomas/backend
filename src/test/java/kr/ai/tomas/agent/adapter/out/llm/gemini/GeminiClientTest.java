package kr.ai.tomas.agent.adapter.out.llm.gemini;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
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
class GeminiClientTest {
	private static final String BASE_URL = "https://generativelanguage.googleapis.com";
	private static final String MODEL = "gemini-2.0-flash";

	private GeminiClient client;

	@Mock
	private RestTemplate restTemplate;
	@Mock
	private GeminiProperties properties;
	@Mock
	private FindCustomerConfigurationUseCase findCustomerConfigurationUseCase;
	@Spy
	private LlmApiExecutor apiExecutor = new LlmApiExecutor(new LlmErrorTranslator());

	@BeforeEach
	void 테스트_환경을_구성한다() {
		client = new GeminiClient(restTemplate, properties, apiExecutor, findCustomerConfigurationUseCase);
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
		when(findCustomerConfigurationUseCase.findLatestLlmSetting("GEMINI"))
			.thenReturn(new LlmSettingResult(null, "GEMINI", "api-key", MODEL));
	}

	@Test
	void 콘텐츠_생성_API를_호출해_응답을_반환한다() {
		/* given */
		final GeminiChatResponse expected = new GeminiChatResponse(List.of(
			new GeminiChatResponse.Candidate(new GeminiChatResponse.Content(
				List.of(new GeminiChatResponse.Part("응답"))))));
		final String uri = BASE_URL + "/v1beta/models/" + MODEL + ":generateContent?key=api-key";
		when(restTemplate.exchange(
			eq(uri),
			eq(HttpMethod.POST),
			any(HttpEntity.class),
			eq(GeminiChatResponse.class)
		)).thenReturn(ResponseEntity.ok(expected));

		/* when */
		final GeminiChatResponse actual = client.generateReply(
			List.of(new GeminiChatRequest.Content("user", List.of(new GeminiChatRequest.Part("안녕")))));

		/* then */
		assertThat(actual).isSameAs(expected);
	}

	@Test
	void 호출이_실패하면_에이전트_예외로_변환한다() {
		/* given */
		when(restTemplate.exchange(
			anyString(), eq(HttpMethod.POST), any(HttpEntity.class), eq(GeminiChatResponse.class)
		)).thenThrow(HttpClientErrorException.create(HttpStatus.BAD_REQUEST, "Bad Request", null, null, null));

		/* when */
		/* then */
		assertThatThrownBy(() -> client.generateReply(
			List.of(new GeminiChatRequest.Content("user", List.of(new GeminiChatRequest.Part("안녕"))))))
			.isInstanceOf(AgentException.class)
			.extracting("code")
			.isEqualTo(AgentErrorCode.LLM_REQUEST_REJECTED.getCode());
	}
}
