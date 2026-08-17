package kr.ai.tomas.agent.application.port.out;

import java.util.List;

import kr.ai.tomas.agent.application.result.AgentMessageResult;

/** LLM 제공자를 추상화합니다. */
public interface LlmPort {
	String generateReply(List<AgentMessageResult> history, String userMessage);
}
