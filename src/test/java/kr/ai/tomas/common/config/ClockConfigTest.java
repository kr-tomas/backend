package kr.ai.tomas.common.config;

import static org.assertj.core.api.Assertions.*;

import java.time.Clock;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import org.junit.jupiter.api.Test;

import lombok.extern.slf4j.Slf4j;

@Slf4j
class ClockConfigTest {
	/** Config가 시스템 타임존과 오늘 날짜를 사용하는 Clock을 제공하는지 검증합니다. */
	@Test
	void 시스템_타임존_기준의_오늘_날짜를_제공한다() {
		/* given */
		final LocalDate before = LocalDate.now();
		final Clock clock = new ClockConfig().clock();
		final LocalDate after = LocalDate.now();
		log.info("Testing system clock configuration. systemZone={}, today={}",
			ZoneId.systemDefault(), LocalDate.now(clock));

		/* when */
		final LocalDate actual = LocalDate.now(clock);

		/* then */
		assertThat(clock.getZone()).isEqualTo(ZoneId.systemDefault());
		assertThat(actual).isIn(List.of(before, after));
		log.info("System clock configuration verified. zone={}, actualDate={}", clock.getZone(), actual);
	}
}
