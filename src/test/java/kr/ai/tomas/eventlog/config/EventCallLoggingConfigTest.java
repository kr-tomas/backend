package kr.ai.tomas.eventlog.config;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;

import kr.ai.tomas.eventlog.adapter.in.aop.EventCallLoggingAspect;
import kr.ai.tomas.eventlog.adapter.in.aop.EventLogValueFormatter;

class EventCallLoggingConfigTest {
	@Test
	void local_프로필에서만_이벤트_송수신_로깅을_구성한다() {
		try (AnnotationConfigApplicationContext inactiveContext = context()) {
			assertThat(inactiveContext.getBeansOfType(EventCallLoggingAspect.class)).isEmpty();
		}

		try (AnnotationConfigApplicationContext activeContext = context(EventCallLoggingConfig.PROFILE)) {
			assertThat(activeContext.getBeansOfType(EventCallLoggingAspect.class)).hasSize(1);
			assertThat(activeContext.getBeansOfType(EventLogValueFormatter.class)).hasSize(1);
		}
	}

	private AnnotationConfigApplicationContext context(final String... profiles) {
		final AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
		context.getEnvironment().setActiveProfiles(profiles);
		context.register(EventCallLoggingConfig.class);
		context.refresh();
		return context;
	}
}
