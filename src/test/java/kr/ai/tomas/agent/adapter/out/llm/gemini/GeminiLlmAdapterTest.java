package kr.ai.tomas.agent.adapter.out.llm.gemini;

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
class GeminiLlmAdapterTest {
	@Mock
	private GeminiClient geminiClient;

	@Test
	void 프로바이더는_GEMINI를_반환한다() {
		assertThat(new GeminiLlmAdapter(geminiClient).provider()).isEqualTo(LlmProvider.GEMINI);
	}

	@Test
	void 대화_이력과_사용자_메시지를_역할별로_변환해_응답을_반환한다() {
		/* given */
		final GeminiLlmAdapter adapter = new GeminiLlmAdapter(geminiClient);
		final List<AgentMessageResult> history = List.of(
			AgentMessageResult.builder().role(MessageRole.USER).content("이전 질문").build(),
			AgentMessageResult.builder().role(MessageRole.ASSISTANT).content("이전 응답").build());
		when(geminiClient.generateReply(anyList())).thenReturn(new GeminiChatResponse(List.of(
			new GeminiChatResponse.Candidate(new GeminiChatResponse.Content(
				List.of(new GeminiChatResponse.Part("응답")))))));

		/* when */
		final String actual = adapter.generateReply(history, "새 질문");

		/* then */
		assertThat(actual).isEqualTo("응답");
		final ArgumentCaptor<List<GeminiChatRequest.Content>> captor = ArgumentCaptor.forClass(List.class);
		verify(geminiClient).generateReply(captor.capture());
		assertThat(captor.getValue()).containsExactly(
			new GeminiChatRequest.Content("user", List.of(new GeminiChatRequest.Part("이전 질문"))),
			new GeminiChatRequest.Content("model", List.of(new GeminiChatRequest.Part("이전 응답"))),
			new GeminiChatRequest.Content("user", List.of(new GeminiChatRequest.Part("새 질문"))));
	}
}
