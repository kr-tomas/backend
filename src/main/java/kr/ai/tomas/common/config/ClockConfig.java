package kr.ai.tomas.common.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {
	/**
	 * 애플리케이션 표준 UTC 시계를 제공합니다.
	 *
	 * @return UTC 시스템 시계
	 */
	@Bean
	Clock clock() {
		return Clock.systemUTC();
	}
}
