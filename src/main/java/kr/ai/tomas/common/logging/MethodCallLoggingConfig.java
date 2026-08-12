package kr.ai.tomas.common.logging;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.context.annotation.Import;

import kr.ai.tomas.common.annotation.NonProductionProfile;

/** 개발 환경에서 함수 호출 흐름을 조회하기 위한 로깅 구성을 제공합니다. */
@NonProductionProfile
@Import(LogValueFormatterConfig.class)
@Configuration(proxyBeanMethods = false)
public class MethodCallLoggingConfig {
	@Bean
	MethodCallLoggingAspect methodCallLoggingAspect(final LogValueFormatter valueFormatter) {
		return new MethodCallLoggingAspect(valueFormatter);
	}
}
