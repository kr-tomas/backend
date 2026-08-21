package kr.ai.tomas.agent.adapter.out.llm.openai;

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
class OpenAiLlmAdapterTest {
	@Mock
	private OpenAiClient openAiClient;

	@Test
	void 프로바이더는_CHATGPT를_반환한다() {
		assertThat(new OpenAiLlmAdapter(openAiClient).provider()).isEqualTo(LlmProvider.CHATGPT);
	}

	@Test
	void 대화_이력과_사용자_메시지를_역할별로_변환해_응답을_반환한다() {
		/* given */
		final OpenAiLlmAdapter adapter = new OpenAiLlmAdapter(openAiClient);
		final List<AgentMessageResult> history = List.of(
			AgentMessageResult.builder().role(MessageRole.USER).content("이전 질문").build(),
			AgentMessageResult.builder().role(MessageRole.ASSISTANT).content("이전 응답").build());
		when(openAiClient.generateReply(anyList()))
			.thenReturn(new OpenAiChatResponse(List.of(new OpenAiChatResponse.Choice(new OpenAiChatResponse.Message("응답")))));

		/* when */
		final String actual = adapter.generateReply(history, "새 질문");

		/* then */
		assertThat(actual).isEqualTo("응답");
		final ArgumentCaptor<List<OpenAiChatRequest.Message>> captor = ArgumentCaptor.forClass(List.class);
		verify(openAiClient).generateReply(captor.capture());
		assertThat(captor.getValue()).containsExactly(
			new OpenAiChatRequest.Message("user", "이전 질문"),
			new OpenAiChatRequest.Message("assistant", "이전 응답"),
			new OpenAiChatRequest.Message("user", "새 질문"));
	}
}
