package kr.ai.tomas.common.logging;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

/** 함수 호출 로그의 안전한 값 변환기를 구성합니다. */
@Configuration(proxyBeanMethods = false)
public class LogValueFormatterConfig {
	@Bean
	LogValueFormatter logValueFormatter() {
		return new LogValueFormatter();
	}
}
