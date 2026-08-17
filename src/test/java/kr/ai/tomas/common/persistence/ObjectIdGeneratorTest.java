package kr.ai.tomas.common.persistence;

import static org.assertj.core.api.Assertions.*;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;

import org.junit.jupiter.api.Test;

class ObjectIdGeneratorTest {

	private final Clock clock = Clock.fixed(Instant.parse("2026-08-10T03:00:00Z"), ZoneOffset.UTC);
	private final ObjectIdGenerator generator = new ObjectIdGenerator(clock);

	/** VISIBLE 모드에서는 타임스탬프가 그대로 노출되고 랜덤값으로 중복이 방지되는지 검증한다. */
	@Test
	void VISIBLE_모드는_타임스탬프를_그대로_노출한다() {
		/* given */

		/* when */
		final ObjectId first = generator.generate("rept", "acct", TimestampMode.VISIBLE);
		final ObjectId second = generator.generate("rept", "acct", TimestampMode.VISIBLE);

		/* then */
		assertThat(first.value()).matches("rept-acct-20260810030000-[0-9A-Za-z]{11}");
		assertThat(first.serviceCode()).isEqualTo("rept");
		assertThat(first.categoryCode()).isEqualTo("acct");
		assertThat(first.timePart()).isEqualTo("20260810030000");
		assertThat(first).isNotEqualTo(second);
	}

	/** HIDDEN 모드에서는 타임스탬프가 해시값으로 감춰지지만 같은 입력이면 동일한 값이 나오는지 검증한다. */
	@Test
	void HIDDEN_모드는_타임스탬프를_해시로_감춘다() {
		/* given */

		/* when */
		final ObjectId first = generator.generate("rept", "acct", TimestampMode.HIDDEN);
		final ObjectId second = generator.generate("rept", "acct", TimestampMode.HIDDEN);

		/* then */
		assertThat(first.timePart()).isNotEqualTo("20260810030000");
		assertThat(first.timePart()).isEqualTo(second.timePart());
		assertThat(first.randomPart()).isNotEqualTo(second.randomPart());
	}

	/** 서비스 코드와 카테고리 코드 형식을 검증한다. */
	@Test
	void 서비스코드와_카테고리코드_형식을_검증한다() {
		/* given & when & then */
		assertThatThrownBy(() -> generator.generate(null, "acct", TimestampMode.VISIBLE))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> generator.generate("re", "acct", TimestampMode.VISIBLE))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> generator.generate("rept", null, TimestampMode.VISIBLE))
			.isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> generator.generate("rept", "ac", TimestampMode.VISIBLE))
			.isInstanceOf(IllegalArgumentException.class);
	}
}
