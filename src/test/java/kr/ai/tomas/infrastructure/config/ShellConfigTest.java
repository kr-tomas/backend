package kr.ai.tomas.infrastructure.config;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import org.junit.jupiter.api.Test;
import org.springframework.shell.core.command.CommandContext;
import org.springframework.shell.core.command.ParsedInput;

import kr.ai.tomas.common.shell.ShellBottomBar;

class ShellConfigTest {
	@Test
	void Shell_프롬프트를_구성하면_TOMAS_브랜드를_표시한다() {
		final ShellBottomBar bottomBar = mock(ShellBottomBar.class);

		assertThat(new ShellConfig().promptProvider(bottomBar).getPrompt().toString()).isEqualTo("tomas ❯ ");
		verify(bottomBar).refresh();
	}

	@Test
	void clear_명령은_하단_입력영역을_복원한다() throws Exception {
		final ShellBottomBar bottomBar = mock(ShellBottomBar.class);
		final CommandContext commandContext = mock(CommandContext.class);
		when(commandContext.parsedInput()).thenReturn(ParsedInput.builder().commandName("clear").build());

		new ShellConfig().shellClearCommand(bottomBar).execute(commandContext);

		verify(bottomBar).clear();
	}
}
