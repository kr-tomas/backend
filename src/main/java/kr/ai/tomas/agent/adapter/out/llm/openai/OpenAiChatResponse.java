package kr.ai.tomas.agent.adapter.out.llm.openai;

import static kr.ai.tomas.agent.domain.exception.AgentErrorCode.*;

import java.util.List;

import kr.ai.tomas.agent.domain.exception.AgentException;

/** OpenAI Chat Completions API 응답입니다. */
public record OpenAiChatResponse(List<Choice> choices) {
	public record Choice(Message message) {
	}

	public record Message(String content) {
	}

	/**
	 * 응답에서 답변 텍스트를 추출합니다.
	 *
	 * @return 답변 텍스트
	 * @throws AgentException 응답에 답변이 없는 경우
	 */
	public String toReply() {
		if (choices == null || choices.isEmpty()) {
			throw new AgentException(LLM_RESPONSE_EMPTY);
		}
		return choices.getFirst().message().content();
	}
}
