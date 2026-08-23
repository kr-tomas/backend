package kr.ai.tomas.agent.adapter.out.llm.openai;

import static kr.ai.tomas.agent.adapter.out.llm.config.LlmRestTemplateConfig.*;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.agent.adapter.out.llm.LlmApiExecutor;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;

/** OpenAI Chat Completions API를 호출합니다. */
@Client
public class OpenAiClient {
	private static final String CHAT_COMPLETIONS_PATH = "/v1/chat/completions";

	private final RestTemplate restTemplate;
	private final OpenAiProperties properties;
	private final LlmApiExecutor apiExecutor;
	private final FindCustomerConfigurationUseCase findCustomerConfigurationUseCase;

	/**
	 * OpenAI Client를 생성합니다.
	 *
	 * @param restTemplate LLM 호출 전용 RestTemplate
	 * @param properties OpenAI 연동 설정
	 * @param apiExecutor LLM API 호출 실행기
	 */
	public OpenAiClient(
		@Qualifier(LLM_REST_TEMPLATE) final RestTemplate restTemplate,
		final OpenAiProperties properties,
		final LlmApiExecutor apiExecutor,
		final FindCustomerConfigurationUseCase findCustomerConfigurationUseCase
	) {
		this.restTemplate = restTemplate;
		this.properties = properties;
		this.apiExecutor = apiExecutor;
		this.findCustomerConfigurationUseCase = findCustomerConfigurationUseCase;
	}

	/**
	 * OpenAI Chat Completions API를 호출해 응답을 조회합니다.
	 *
	 * @param messages 대화 메시지 목록
	 * @return OpenAI 응답
	 */
	public OpenAiChatResponse generateReply(final List<OpenAiChatRequest.Message> messages) {
		final var setting = findCustomerConfigurationUseCase.findLatestLlmSetting(LlmProvider.CHATGPT.name());
		final HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.setBearerAuth(setting.apiKey());

		return apiExecutor.execute(() -> restTemplate.exchange(
			properties.getBaseUrl() + CHAT_COMPLETIONS_PATH,
			HttpMethod.POST,
			new HttpEntity<>(new OpenAiChatRequest(setting.model(), messages), headers),
			OpenAiChatResponse.class
		));
	}
}
