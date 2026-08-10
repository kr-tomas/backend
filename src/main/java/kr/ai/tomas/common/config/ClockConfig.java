package kr.ai.tomas.common.config;

import java.time.Clock;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ClockConfig {
	/**
	 * 서버 시스템 타임존을 기준으로 현재 날짜와 시각을 제공하는 Clock을 생성합니다.
	 *
	 * @return 시스템 기본 타임존을 사용하는 Clock
	 */
	@Bean
	Clock clock() {
		return Clock.systemDefaultZone();
	}
}
