package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.application.result.AuthTokenResult;

class TossAuthTokenTest {

	@Test
	@DisplayName("TossAuthToken을 AuthTokenResult로 변환한다")
	void toResult() {
		/* Given */
		TossAuthToken token = new TossAuthToken(
			"access-token",
			3600
		);
		/* When */
		AuthTokenResult result = token.toResult();

		/* Then */
		assertThat(result).isNotNull();
	}

	@Nested
	@DisplayName("토큰 만료 여부 검증")
	class ExpiredTest {

		@Test
		@DisplayName("토큰 만료 시간이 현재 시간보다 이후이면 만료되지 않은 토큰이다")
		void isNotExpired() {
			/* given */
			TossAuthToken token = new TossAuthToken(
				"access-token",
				3600
			);
			/* when */
			boolean result = token.isExpired();
			/* then */
			assertThat(result).isFalse();
		}

		@Test
		@DisplayName("토큰 만료 시간이 현재 시간보다 이전이면 만료된 토큰이다")
		void isExpired() {
			/* given */
			TossAuthToken token = new TossAuthToken(
				"access-token",
				-3600
			);
			/* when */
			boolean result = token.isExpired();
			/* then */
			assertThat(result).isTrue();
		}
	}
}