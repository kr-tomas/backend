package kr.ai.tomas.common.shell;

import java.util.Objects;

import tools.jackson.core.JacksonException;
import tools.jackson.databind.ObjectMapper;

import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
public class ShellOutput {
	private final ObjectMapper objectMapper;

	public String print(final Object value) {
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
}
