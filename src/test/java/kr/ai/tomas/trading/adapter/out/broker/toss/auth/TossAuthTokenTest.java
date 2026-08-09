package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.application.result.AuthTokenResult;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class TossAuthTokenTest {

	@Test
	@DisplayName("TossAuthToken을 AuthTokenResult로 변환한다")
	void toResult() {
		/* given */
		TossAuthToken token = new TossAuthToken(
			"access-token",
			3600
		);
		log.info("Testing token conversion. tokenType={}, expiresAt={}", token.getTokenType(), token.getExpiresIn());
		/* when */
		AuthTokenResult result = token.toResult();
		log.info("Token conversion completed. broker={}, tokenType={}, expiresAt={}",
			result.broker(), result.tokenType(), result.expiresIn());

		/* then */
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
			log.info("Testing valid token expiration. expiresAt={}", token.getExpiresIn());
			/* when */
			boolean result = token.isExpired();
			log.info("Valid token expiration result. expired={}", result);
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
			log.info("Testing expired token. expiresAt={}", token.getExpiresIn());
			/* when */
			boolean result = token.isExpired();
			log.info("Expired token result. expired={}", result);
			/* then */
			assertThat(result).isTrue();
		}
	}
}
