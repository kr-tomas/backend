package kr.ai.tomas.agent.adapter.out.llm.claude;

import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

/** Anthropic Messages API 요청입니다. */
public record ClaudeChatRequest(
	String model,
	@JsonProperty("max_tokens") int maxTokens,
	List<Message> messages
) {
	public record Message(String role, String content) {
	}
}
