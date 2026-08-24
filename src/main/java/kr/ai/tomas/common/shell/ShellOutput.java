package kr.ai.tomas.common.shell;

import java.util.Arrays;
import java.util.Objects;

import org.jline.terminal.Terminal;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ShellOutput {
	private final ObjectMapper objectMapper;
	private final Terminal terminal;

	public String print(final Object value) {
		return panel(serialize(value)).render(terminal);
	}

	private String serialize(final Object value) {
		if (value == null) {
			return "OK";
		}
		if (value instanceof String text) {
			return text;
		}
		try {
			return objectMapper.writerWithDefaultPrettyPrinter().writeValueAsString(value);
		} catch (JacksonException exception) {
			return Objects.toString(value);
		}
	}

	private ShellPanel panel(final String text) {
		final ShellPanel panel = ShellPanel.titled("실행 결과");
		Arrays.stream(text.split("\\R", -1)).forEach(line -> panel.row("", line));
		return panel;
	}
}
