package kr.ai.tomas.common.annotation;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.AnnotationConfigApplicationContext;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

class NonProductionProfileTest {
	private static final Logger log = LoggerFactory.getLogger(NonProductionProfileTest.class);

	@Test
	void 허용된_비운영_프로필에서_Bean을_활성화한다() {
		for (final String profile : new String[]{"local", "dev"}) {
			try (AnnotationConfigApplicationContext context = context(profile)) {
				assertThat(context.containsBean("nonProductionBean")).isTrue();
				log.info("Non-production bean activated. profile={}", profile);
			}
		}
	}

	@Test
	void 운영_프로필에서는_Bean을_활성화하지_않는다() {
		try (AnnotationConfigApplicationContext context = context("prod")) {
			assertThat(context.containsBean("nonProductionBean")).isFalse();
			log.info("Non-production bean rejected. profile=prod");
		}
	}

	private AnnotationConfigApplicationContext context(final String profile) {
		final AnnotationConfigApplicationContext context = new AnnotationConfigApplicationContext();
		context.getEnvironment().setActiveProfiles(profile);
		context.register(TestConfig.class);
		context.refresh();
		return context;
	}

	@Configuration(proxyBeanMethods = false)
	static class TestConfig {
		@Bean
		@NonProductionProfile
		String nonProductionBean() {
			return "enabled";
		}
	}
}
