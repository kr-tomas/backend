package kr.ai.tomas.agent.adapter.out.llm.gemini;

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

/** Google Gemini를 호출하는 LLM 어댑터입니다. API 키가 설정된 경우에만 등록됩니다. */
@Adapter(type = AdapterType.OUT)
@ConditionalOnProperty(name = "agent.llm.test-stub", havingValue = "false", matchIfMissing = true)
@RequiredArgsConstructor
public class GeminiLlmAdapter implements LlmPort {
	private static final String USER_ROLE = "user";
	private static final String MODEL_ROLE = "model";

	private final GeminiClient geminiClient;

	@Override
	public LlmProvider provider() {
		return LlmProvider.GEMINI;
	}

	@Override
	public String generateReply(final List<AgentMessageResult> history, final String userMessage) {
		final List<GeminiChatRequest.Content> contents = new ArrayList<>();
		for (final AgentMessageResult message : history) {
			contents.add(new GeminiChatRequest.Content(
				toRole(message.role()), List.of(new GeminiChatRequest.Part(message.content()))));
		}
		contents.add(new GeminiChatRequest.Content(USER_ROLE, List.of(new GeminiChatRequest.Part(userMessage))));
		return geminiClient.generateReply(contents).toReply();
	}

	private String toRole(final MessageRole role) {
		return role == MessageRole.ASSISTANT ? MODEL_ROLE : USER_ROLE;
	}
}
