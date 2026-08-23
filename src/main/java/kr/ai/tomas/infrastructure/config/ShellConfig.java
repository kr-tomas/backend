package kr.ai.tomas.infrastructure.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import tools.jackson.databind.ObjectMapper;

import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.shell.ShellOutput;

@Configuration
@NonProductionProfile
public class ShellConfig {
	@Bean
	ShellOutput shellOutput(final ObjectMapper objectMapper) {
		return new ShellOutput(objectMapper);
	}
}
