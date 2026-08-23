package kr.ai.tomas.infrastructure.config;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ShellConfigTest {
	@Test
	void Shell_프롬프트를_구성하면_TOMAS_브랜드를_표시한다() {
		assertThat(new ShellConfig().promptProvider().getPrompt().toString()).isEqualTo("tomas ❯ ");
	}
}
