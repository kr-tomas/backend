package kr.ai.tomas.agent.adapter.out.llm.config;

import java.time.Duration;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.http.client.SimpleClientHttpRequestFactory;
import org.springframework.web.client.RestTemplate;

/** LLM 프로바이더 호출 전용 {@link RestTemplate} 빈을 제공합니다. */
@Configuration
public class LlmRestTemplateConfig {
	public static final String LLM_REST_TEMPLATE = "llmRestTemplate";

	@Value("${agent.llm.timeout.connect-millis:3000}")
	private long connectTimeoutMillis;
	@Value("${agent.llm.timeout.read-millis:20000}")
	private long readTimeoutMillis;

	/**
	 * LLM 프로바이더 호출에 사용할 전용 RestTemplate을 생성합니다.
	 *
	 * @return LLM 호출용 RestTemplate
	 */
	@Bean(LLM_REST_TEMPLATE)
	public RestTemplate llmRestTemplate() {
		final SimpleClientHttpRequestFactory factory = new SimpleClientHttpRequestFactory();
		factory.setConnectTimeout(Duration.ofMillis(connectTimeoutMillis));
		factory.setReadTimeout(Duration.ofMillis(readTimeoutMillis));
		return new RestTemplate(factory);
	}
}
