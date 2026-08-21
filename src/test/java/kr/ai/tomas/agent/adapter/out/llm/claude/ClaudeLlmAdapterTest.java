package kr.ai.tomas.agent.adapter.out.llm.claude;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.agent.domain.type.MessageRole;

@ExtendWith(MockitoExtension.class)
class ClaudeLlmAdapterTest {
	@Mock
	private ClaudeClient claudeClient;

	@Test
	void 프로바이더는_CLAUDE를_반환한다() {
		assertThat(new ClaudeLlmAdapter(claudeClient).provider()).isEqualTo(LlmProvider.CLAUDE);
	}

	@Test
	void 대화_이력과_사용자_메시지를_역할별로_변환해_응답을_반환한다() {
		/* given */
		final ClaudeLlmAdapter adapter = new ClaudeLlmAdapter(claudeClient);
		final List<AgentMessageResult> history = List.of(
			AgentMessageResult.builder().role(MessageRole.USER).content("이전 질문").build(),
			AgentMessageResult.builder().role(MessageRole.ASSISTANT).content("이전 응답").build());
		when(claudeClient.generateReply(anyList()))
			.thenReturn(new ClaudeChatResponse(List.of(new ClaudeChatResponse.Content("응답"))));

		/* when */
		final String actual = adapter.generateReply(history, "새 질문");

		/* then */
		assertThat(actual).isEqualTo("응답");
		final ArgumentCaptor<List<ClaudeChatRequest.Message>> captor = ArgumentCaptor.forClass(List.class);
		verify(claudeClient).generateReply(captor.capture());
		assertThat(captor.getValue()).containsExactly(
			new ClaudeChatRequest.Message("user", "이전 질문"),
			new ClaudeChatRequest.Message("assistant", "이전 응답"),
			new ClaudeChatRequest.Message("user", "새 질문"));
	}
}
