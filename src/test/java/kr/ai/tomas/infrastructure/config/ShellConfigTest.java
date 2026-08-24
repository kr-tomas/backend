package kr.ai.tomas.infrastructure.config;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.shell.ShellBottomBar;

class ShellConfigTest {
	@Test
	void Shell_프롬프트를_구성하면_TOMAS_브랜드를_표시한다() {
		final ShellBottomBar bottomBar = mock(ShellBottomBar.class);

		assertThat(new ShellConfig().promptProvider(bottomBar).getPrompt().toString()).isEqualTo("tomas ❯ ");
		verify(bottomBar).refresh();
	}
}
