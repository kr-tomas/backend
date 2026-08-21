package kr.ai.tomas.agent.application.port.out;

import java.util.List;

import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.agent.domain.type.LlmProvider;

/** LLM 제공자를 추상화합니다. */
public interface LlmPort {
	LlmProvider provider();

	String generateReply(List<AgentMessageResult> history, String userMessage);
}