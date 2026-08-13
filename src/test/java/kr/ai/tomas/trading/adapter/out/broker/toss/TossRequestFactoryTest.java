package kr.ai.tomas.trading.adapter.out.broker.toss;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpEntity;
import org.springframework.http.MediaType;

import lombok.extern.slf4j.Slf4j;

@Slf4j
class TossRequestFactoryTest {
	private static final String ACCOUNT_HEADER = "X-Tossinvest-Account";

	private final TossRequestFactory tossRequestFactory = new TossRequestFactory();

	/**
	 * 액세스 토큰만 사용하는 요청에 인증 헤더만 담기는지 검증합니다.
	 */
	@Test
	void 액세스_토큰만_전달하면_인증_헤더만_담는다() {
		/* given */
		String accessToken = "access-token";
		log.info("인증 헤더 구성을 테스트합니다.");

		/* when */
		HttpEntity<Void> actual = tossRequestFactory.authorized(accessToken);

		/* then */
		assertThat(actual.getHeaders().getFirst("Authorization")).isEqualTo("Bearer access-token");
		assertThat(actual.getHeaders().containsHeader(ACCOUNT_HEADER)).isFalse();
		assertThat(actual.getBody()).isNull();
	}

	/**
	 * 계좌 순번을 전달하면 계좌 헤더가 함께 담기는지 검증합니다.
	 */
	@Test
	void 계좌_순번을_전달하면_계좌_헤더를_함께_담는다() {
		/* given */
		log.info("계좌 헤더 구성을 테스트합니다. accountSequence={}", 2);

		/* when */
		HttpEntity<Void> actual = tossRequestFactory.accountScoped("access-token", 2);

		/* then */
		assertThat(actual.getHeaders().getFirst("Authorization")).isEqualTo("Bearer access-token");
		assertThat(actual.getHeaders().getFirst(ACCOUNT_HEADER)).isEqualTo("2");
	}

	/**
	 * JSON 본문 요청에 인증, 계좌 헤더와 본문이 함께 담기는지 검증합니다.
	 */
	@Test
	void JSON_본문을_전달하면_헤더와_본문을_함께_담는다() {
		/* given */
		TossAccountScopedRequest request = new TossAccountScopedRequest("access-token", 3);
		log.info("JSON 본문 요청 구성을 테스트합니다. accountSequence={}", request.accountSequence());

		/* when */
		HttpEntity<String> actual = tossRequestFactory.jsonBody(request, "body");

		/* then */
		assertThat(actual.getBody()).isEqualTo("body");
		assertThat(actual.getHeaders().getContentType()).isEqualTo(MediaType.APPLICATION_JSON);
		assertThat(actual.getHeaders().getFirst("Authorization")).isEqualTo("Bearer access-token");
		assertThat(actual.getHeaders().getFirst(ACCOUNT_HEADER)).isEqualTo("3");
	}
}
