package kr.ai.tomas.agent.domain.type;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.agent.domain.exception.AgentErrorCode;
import kr.ai.tomas.agent.domain.exception.AgentException;

class LlmProviderTest {
	@Test
	void 공백과_대소문자가_있어도_정규화해_프로바이더를_조회한다() {
		assertThat(LlmProvider.from(" chatgpt ")).isEqualTo(LlmProvider.CHATGPT);
	}

	@Test
	void 코드가_없으면_예외가_발생한다() {
		assertThatThrownBy(() -> LlmProvider.from(" "))
			.isInstanceOf(AgentException.class)
			.extracting("code")
			.isEqualTo(AgentErrorCode.UNSUPPORTED_LLM_PROVIDER.getCode());
	}

	@Test
	void 지원하지_않는_코드면_예외가_발생한다() {
		assertThatThrownBy(() -> LlmProvider.from("BEDROCK"))
			.isInstanceOf(AgentException.class)
			.extracting("code")
			.isEqualTo(AgentErrorCode.UNSUPPORTED_LLM_PROVIDER.getCode());
	}
}
