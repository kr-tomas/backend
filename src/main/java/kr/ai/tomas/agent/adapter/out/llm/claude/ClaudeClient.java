package kr.ai.tomas.agent.adapter.out.llm.claude;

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

/** Anthropic Claude Messages API를 호출합니다. */
@Client
public class ClaudeClient {
	private static final String MESSAGES_PATH = "/v1/messages";
	private static final String API_KEY_HEADER = "x-api-key";
	private static final String ANTHROPIC_VERSION_HEADER = "anthropic-version";
	private static final int MAX_TOKENS = 1024;

	private final RestTemplate restTemplate;
	private final ClaudeProperties properties;
	private final LlmApiExecutor apiExecutor;
	private final FindCustomerConfigurationUseCase findCustomerConfigurationUseCase;

	/**
	 * Claude Client를 생성합니다.
	 *
	 * @param restTemplate LLM 호출 전용 RestTemplate
	 * @param properties Claude 연동 설정
	 * @param apiExecutor LLM API 호출 실행기
	 */
	public ClaudeClient(
		@Qualifier(LLM_REST_TEMPLATE) final RestTemplate restTemplate,
		final ClaudeProperties properties,
		final LlmApiExecutor apiExecutor,
		final FindCustomerConfigurationUseCase findCustomerConfigurationUseCase
	) {
		this.restTemplate = restTemplate;
		this.properties = properties;
		this.apiExecutor = apiExecutor;
		this.findCustomerConfigurationUseCase = findCustomerConfigurationUseCase;
	}

	/**
	 * Claude Messages API를 호출해 응답을 조회합니다.
	 *
	 * @param messages 대화 메시지 목록
	 * @return Claude 응답
	 */
	public ClaudeChatResponse generateReply(final List<ClaudeChatRequest.Message> messages) {
		final var setting = findCustomerConfigurationUseCase.findLatestLlmSetting(LlmProvider.CLAUDE.name());
		final HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);
		headers.set(API_KEY_HEADER, setting.apiKey());
		headers.set(ANTHROPIC_VERSION_HEADER, properties.getAnthropicVersion());

		return apiExecutor.execute(() -> restTemplate.exchange(
			properties.getBaseUrl() + MESSAGES_PATH,
			HttpMethod.POST,
			new HttpEntity<>(new ClaudeChatRequest(setting.model(), MAX_TOKENS, messages), headers),
			ClaudeChatResponse.class
		));
	}
}
