package kr.ai.tomas.agent.adapter.out.llm.claude;

import java.util.ArrayList;
import java.util.List;

import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;

import kr.ai.tomas.agent.application.port.out.LlmPort;
import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.agent.domain.type.MessageRole;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import lombok.RequiredArgsConstructor;

/** Anthropic Claude를 호출하는 LLM 어댑터입니다. API 키가 설정된 경우에만 등록됩니다. */
@Adapter(type = AdapterType.OUT)
@ConditionalOnProperty(name = "agent.llm.test-stub", havingValue = "false", matchIfMissing = true)
@RequiredArgsConstructor
public class ClaudeLlmAdapter implements LlmPort {
	private static final String USER_ROLE = "user";
	private static final String ASSISTANT_ROLE = "assistant";

	private final ClaudeClient claudeClient;

	@Override
	public LlmProvider provider() {
		return LlmProvider.CLAUDE;
	}

	@Override
	public String generateReply(final List<AgentMessageResult> history, final String userMessage) {
		final List<ClaudeChatRequest.Message> messages = new ArrayList<>();
		for (final AgentMessageResult message : history) {
			messages.add(new ClaudeChatRequest.Message(toRole(message.role()), message.content()));
		}
		messages.add(new ClaudeChatRequest.Message(USER_ROLE, userMessage));
		return claudeClient.generateReply(messages).toReply();
	}

	private String toRole(final MessageRole role) {
		return role == MessageRole.ASSISTANT ? ASSISTANT_ROLE : USER_ROLE;
	}
}
