package kr.ai.tomas.common.shell;

import static org.assertj.core.api.Assertions.*;

import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.List;

import org.jline.terminal.Terminal;
import org.jline.terminal.impl.DumbTerminal;
import org.junit.jupiter.api.Test;

import tools.jackson.databind.json.JsonMapper;

class ShellOutputTest {
	private final ShellOutput shellOutput = new ShellOutput(JsonMapper.builder().build(), dumbTerminal());

	@Test
	void 객체_결과를_공통_패널로_출력한다() {
		final String output = shellOutput.print(new Result("토마스", List.of("TOSS", "CHATGPT")));

		assertThat(output).contains("실행 결과", "name", "토마스", "TOSS", "CHATGPT");
		assertThat(output.lines()).allMatch(line -> line.startsWith("│") || line.startsWith("╭") || line.startsWith("╰"));
	}

	@Test
	void 값이_없으면_OK를_공통_패널로_출력한다() {
		assertThat(shellOutput.print(null)).contains("실행 결과", "OK");
	}

	private static Terminal dumbTerminal() {
		try {
			return new DumbTerminal("test", "dumb", InputStream.nullInputStream(), OutputStream.nullOutputStream(),
				StandardCharsets.UTF_8);
		} catch (IOException exception) {
			throw new IllegalStateException(exception);
		}
	}

	private record Result(String name, List<String> providers) {
	}
}
