package kr.ai.tomas.common.persistence;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

class ObjectIdTest {

	private static final String VALID = "rept-acct-20260810030000-abc1234defg";

	/** 유효한 문자열을 ObjectId로 파싱하고 각 구성요소를 분해할 수 있는지 검증한다. */
	@Test
	void 유효한_문자열을_파싱하고_구성요소를_분해한다() {
		/* given & when */
		final ObjectId objectId = ObjectId.of(VALID);

		/* then */
		assertThat(objectId.serviceCode()).isEqualTo("rept");
		assertThat(objectId.categoryCode()).isEqualTo("acct");
		assertThat(objectId.timePart()).isEqualTo("20260810030000");
		assertThat(objectId.randomPart()).isEqualTo("abc1234defg");
		assertThat(objectId.toString()).isEqualTo(VALID);
	}

	/** 형식에 맞지 않는 문자열과 null을 거부하는지 검증한다. */
	@Test
	void 잘못된_형식은_거부한다() {
		/* given & when & then */
		assertThatThrownBy(() -> ObjectId.of(null)).isInstanceOf(NullPointerException.class);
		assertThatThrownBy(() -> ObjectId.of("invalid")).isInstanceOf(IllegalArgumentException.class);
		assertThatThrownBy(() -> ObjectId.of("re-acct-20260810030000-abc1234defg"))
			.isInstanceOf(IllegalArgumentException.class);
	}

	/** 문자열 값 기준 사전순으로 비교하는지 검증한다. */
	@Test
	void 문자열_값_기준으로_비교한다() {
		/* given */
		final ObjectId smaller = ObjectId.of("rept-acct-20260810030000-aaa1234defg");
		final ObjectId larger = ObjectId.of("rept-acct-20260810030000-bbb1234defg");

		/* when & then */
		assertThat(smaller.compareTo(larger)).isNegative();
		assertThat(larger.compareTo(smaller)).isPositive();
		assertThat(smaller.compareTo(ObjectId.of(smaller.value()))).isZero();
	}
}
