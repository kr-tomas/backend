package kr.ai.tomas.agent.application.service;

import static org.assertj.core.api.Assertions.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.agent.application.port.out.LlmPort;
import kr.ai.tomas.agent.application.result.AgentMessageResult;
import kr.ai.tomas.agent.domain.exception.AgentErrorCode;
import kr.ai.tomas.agent.domain.exception.AgentException;
import kr.ai.tomas.agent.domain.type.LlmProvider;

class LlmProviderRegistryTest {
	@Test
	void 등록된_프로바이더에_해당하는_LLM_포트를_반환한다() {
		/* given */
		final LlmPort chatGptPort = 스텁_포트를_생성한다(LlmProvider.CHATGPT);
		final LlmPort claudePort = 스텁_포트를_생성한다(LlmProvider.CLAUDE);
		final LlmProviderRegistry registry = new LlmProviderRegistry(List.of(chatGptPort, claudePort));

		/* when */
		final LlmPort actual = registry.resolve(LlmProvider.CLAUDE);

		/* then */
		assertThat(actual).isSameAs(claudePort);
	}

	@Test
	void 등록되지_않은_프로바이더를_조회하면_예외가_발생한다() {
		/* given */
		final LlmProviderRegistry registry = new LlmProviderRegistry(
			List.of(스텁_포트를_생성한다(LlmProvider.CHATGPT)));

		/* when */
		/* then */
		assertThatThrownBy(() -> registry.resolve(LlmProvider.GEMINI))
			.isInstanceOf(AgentException.class)
			.extracting("code")
			.isEqualTo(AgentErrorCode.UNSUPPORTED_LLM_PROVIDER.getCode());
	}

	private LlmPort 스텁_포트를_생성한다(final LlmProvider provider) {
		return new LlmPort() {
			@Override
			public LlmProvider provider() {
				return provider;
			}

			@Override
			public String generateReply(final List<AgentMessageResult> history, final String userMessage) {
				return "stub";
			}
		};
	}
}
