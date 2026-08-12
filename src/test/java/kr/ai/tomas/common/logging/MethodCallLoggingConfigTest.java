package kr.ai.tomas.common.logging;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

class MethodCallLoggingConfigTest {
	@Test
	void 비운영_프로필에서_함수_호출_로깅을_구성한다() {
		try (AnnotationConfigApplicationContext inactiveContext = context()) {
			assertThat(inactiveContext.getBeansOfType(MethodCallLoggingAspect.class)).isEmpty();
		}

		for (final String profile : new String[]{"local", "dev"}) {
			try (AnnotationConfigApplicationContext activeContext = context(profile)) {
				assertThat(activeContext.getBeansOfType(MethodCallLoggingAspect.class)).hasSize(1);
				assertThat(activeContext.getBeansOfType(LogValueFormatter.class)).hasSize(1);
			}
		}
	}

	private AnnotationConfigApplicationContext context(final String... profiles) {
		final AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
		context.getEnvironment().setActiveProfiles(profiles);
		context.register(MethodCallLoggingConfig.class);
		context.refresh();
		return context;
	}
}
