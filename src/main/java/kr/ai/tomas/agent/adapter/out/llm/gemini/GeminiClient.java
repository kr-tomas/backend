package kr.ai.tomas.agent.adapter.out.llm.gemini;

import static kr.ai.tomas.agent.adapter.out.llm.config.LlmRestTemplateConfig.*;

import java.util.List;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import kr.ai.tomas.agent.adapter.out.llm.LlmApiExecutor;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;

/** Google Gemini generateContent API를 호출합니다. */
@Client
public class GeminiClient {
	private static final String GENERATE_CONTENT_PATH_TEMPLATE = "/v1beta/models/{model}:generateContent";
	private static final String API_KEY_PARAMETER = "key";

	private final RestTemplate restTemplate;
	private final GeminiProperties properties;
	private final LlmApiExecutor apiExecutor;
	private final FindCustomerConfigurationUseCase findCustomerConfigurationUseCase;

	/**
	 * Gemini Client를 생성합니다.
	 *
	 * @param restTemplate LLM 호출 전용 RestTemplate
	 * @param properties Gemini 연동 설정
	 * @param apiExecutor LLM API 호출 실행기
	 */
	public GeminiClient(
		@Qualifier(LLM_REST_TEMPLATE) final RestTemplate restTemplate,
		final GeminiProperties properties,
		final LlmApiExecutor apiExecutor,
		final FindCustomerConfigurationUseCase findCustomerConfigurationUseCase
	) {
		this.restTemplate = restTemplate;
		this.properties = properties;
		this.apiExecutor = apiExecutor;
		this.findCustomerConfigurationUseCase = findCustomerConfigurationUseCase;
	}

	/**
	 * Gemini generateContent API를 호출해 응답을 조회합니다.
	 *
	 * @param contents 대화 컨텐츠 목록
	 * @return Gemini 응답
	 */
	public GeminiChatResponse generateReply(final List<GeminiChatRequest.Content> contents) {
		final var setting = findCustomerConfigurationUseCase.findLatestLlmSetting(LlmProvider.GEMINI.name());
		final String uri = UriComponentsBuilder
			.fromUriString(properties.getBaseUrl() + GENERATE_CONTENT_PATH_TEMPLATE)
			.queryParam(API_KEY_PARAMETER, setting.apiKey())
			.buildAndExpand(setting.model())
			.toUriString();

		final HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_JSON);

		return apiExecutor.execute(() -> restTemplate.exchange(
			uri,
			HttpMethod.POST,
			new HttpEntity<>(new GeminiChatRequest(contents), headers),
			GeminiChatResponse.class
		));
	}
}
