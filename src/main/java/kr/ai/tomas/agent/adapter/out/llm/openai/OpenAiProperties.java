package kr.ai.tomas.agent.adapter.out.llm.openai;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

@Getter
@Configuration
public class OpenAiProperties {
	@Value("${agent.llm.openai.base-url}")
	private String baseUrl;
}
