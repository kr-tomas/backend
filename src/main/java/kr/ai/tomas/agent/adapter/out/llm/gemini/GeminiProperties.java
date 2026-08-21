package kr.ai.tomas.agent.adapter.out.llm.gemini;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

@Getter
@Configuration
public class GeminiProperties {
	@Value("${agent.llm.gemini.base-url}")
	private String baseUrl;
	@Value("${agent.llm.gemini.api-key}")
	private String apiKey;
	@Value("${agent.llm.gemini.model}")
	private String model;
}
