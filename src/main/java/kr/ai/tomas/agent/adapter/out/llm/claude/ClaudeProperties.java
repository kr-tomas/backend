package kr.ai.tomas.agent.adapter.out.llm.claude;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

@Getter
@Configuration
public class ClaudeProperties {
	@Value("${agent.llm.claude.base-url}")
	private String baseUrl;
	@Value("${agent.llm.claude.api-key}")
	private String apiKey;
	@Value("${agent.llm.claude.model}")
	private String model;
	@Value("${agent.llm.claude.anthropic-version}")
	private String anthropicVersion;
}
