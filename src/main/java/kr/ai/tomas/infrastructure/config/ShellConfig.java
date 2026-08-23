package kr.ai.tomas.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.shell.jline.PromptProvider;

import org.jline.utils.AttributedStringBuilder;
import org.jline.utils.AttributedStyle;

import tools.jackson.databind.ObjectMapper;

import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.shell.ShellOutput;

@Configuration
@NonProductionProfile
public class ShellConfig {
	@Bean
	PromptProvider promptProvider() {
		return () -> new AttributedStringBuilder()
			.style(AttributedStyle.DEFAULT.bold().foreground(AttributedStyle.CYAN))
			.append("tomas")
			.style(AttributedStyle.DEFAULT.foreground(AttributedStyle.GREEN))
			.append(" ❯ ")
			.toAttributedString();
	}

	@Bean
	ShellOutput shellOutput(final ObjectMapper objectMapper) {
		return new ShellOutput(objectMapper);
	}
}
