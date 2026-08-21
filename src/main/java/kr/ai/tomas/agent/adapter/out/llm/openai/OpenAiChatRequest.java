package kr.ai.tomas.agent.adapter.out.llm.openai;

import java.util.List;

/** OpenAI Chat Completions API 요청입니다. */
public record OpenAiChatRequest(String model, List<Message> messages) {
	public record Message(String role, String content) {
	}
}
