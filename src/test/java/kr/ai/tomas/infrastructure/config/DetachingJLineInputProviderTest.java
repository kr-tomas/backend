package kr.ai.tomas.infrastructure.config;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.io.IOException;

import org.jline.reader.LineReader;
import org.junit.jupiter.api.Test;

class DetachingJLineInputProviderTest {
	@Test
	void exit를_입력하면_현재_Shell_접속만_분리한다() throws IOException {
		final LineReader lineReader = mock(LineReader.class, RETURNS_DEEP_STUBS);
		final ProcessBuilder processBuilder = mock(ProcessBuilder.class);
		when(lineReader.readLine(anyString())).thenReturn("exit");
		when(processBuilder.start()).thenReturn(mock(Process.class));

		assertThat(new DetachingJLineInputProvider(lineReader, () -> processBuilder).readInput()).isEmpty();
		verify(processBuilder).start();
	}

	@Test
	void 일반_명령을_입력하면_그대로_반환한다() {
		final LineReader lineReader = mock(LineReader.class, RETURNS_DEEP_STUBS);
		final ProcessBuilder processBuilder = mock(ProcessBuilder.class);
		when(lineReader.readLine(anyString())).thenReturn("status");

		assertThat(new DetachingJLineInputProvider(lineReader, () -> processBuilder).readInput()).isEqualTo("status");
		verifyNoInteractions(processBuilder);
	}
}
