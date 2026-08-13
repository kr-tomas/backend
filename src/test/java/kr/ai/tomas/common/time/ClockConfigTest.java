package kr.ai.tomas.common.time;

import static org.assertj.core.api.Assertions.*;

import java.time.Clock;
import java.time.ZoneId;

import org.junit.jupiter.api.Test;

class ClockConfigTest {
	/** Config가 한국 타임존을 사용하는 Clock을 제공하는지 검증합니다. */
	@Test
	void 한국_타임존을_제공한다() {
		/* given */
		final Clock clock = new ClockConfig().clock();

		/* then */
		assertThat(clock.getZone()).isEqualTo(ZoneId.of("Asia/Seoul"));
	}
}
