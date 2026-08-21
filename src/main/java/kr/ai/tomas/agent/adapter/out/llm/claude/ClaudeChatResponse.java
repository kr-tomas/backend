package kr.ai.tomas.agent.adapter.out.llm.claude;

import static kr.ai.tomas.agent.domain.exception.AgentErrorCode.*;

import java.util.List;

import kr.ai.tomas.agent.domain.exception.AgentException;

/** Anthropic Messages API 응답입니다. */
public record ClaudeChatResponse(List<Content> content) {
	public record Content(String text) {
	}

	/**
	 * 응답에서 답변 텍스트를 추출합니다.
	 *
	 * @return 답변 텍스트
	 * @throws AgentException 응답에 답변이 없는 경우
	 */
	public String toReply() {
		if (content == null || content.isEmpty()) {
			throw new AgentException(LLM_RESPONSE_EMPTY);
		}
		return content.getFirst().text();
	}
}
