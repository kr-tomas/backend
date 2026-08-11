package kr.ai.tomas.eventlog.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Profile;

import kr.ai.tomas.eventlog.adapter.in.aop.EventCallLoggingAspect;
import kr.ai.tomas.eventlog.adapter.in.aop.EventLogValueFormatter;

/** 로컬 환경에서 이벤트 송신과 수신 흐름을 조회하기 위한 로깅 구성을 제공합니다. */
@Profile(EventCallLoggingConfig.PROFILE)
@Configuration(proxyBeanMethods = false)
public class EventCallLoggingConfig {
	public static final String PROFILE = "local";

	@Bean
	EventLogValueFormatter eventLogValueFormatter() {
		return new EventLogValueFormatter();
	}

	@Bean
	EventCallLoggingAspect eventCallLoggingAspect(final EventLogValueFormatter valueFormatter) {
		return new EventCallLoggingAspect(valueFormatter);
	}
}
