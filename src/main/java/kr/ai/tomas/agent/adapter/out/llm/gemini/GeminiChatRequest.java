package kr.ai.tomas.agent.adapter.out.llm.gemini;

import java.util.List;

/** Gemini generateContent API 요청입니다. */
public record GeminiChatRequest(List<Content> contents) {
	public record Content(String role, List<Part> parts) {
	}

	public record Part(String text) {
	}
}
