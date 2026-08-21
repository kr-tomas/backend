package kr.ai.tomas.agent.adapter.out.llm.gemini;

import static kr.ai.tomas.agent.domain.exception.AgentErrorCode.*;

import java.util.List;

import kr.ai.tomas.agent.domain.exception.AgentException;

/** Gemini generateContent API 응답입니다. */
public record GeminiChatResponse(List<Candidate> candidates) {
	public record Candidate(Content content) {
	}

	public record Content(List<Part> parts) {
	}

	public record Part(String text) {
	}

	/**
	 * 응답에서 답변 텍스트를 추출합니다.
	 *
	 * @return 답변 텍스트
	 * @throws AgentException 응답에 답변이 없는 경우
	 */
	public String toReply() {
		if (candidates == null || candidates.isEmpty()) {
			throw new AgentException(LLM_RESPONSE_EMPTY);
		}
		final List<Part> parts = candidates.getFirst().content().parts();
		if (parts == null || parts.isEmpty()) {
			throw new AgentException(LLM_RESPONSE_EMPTY);
		}
		return parts.getFirst().text();
	}
}
