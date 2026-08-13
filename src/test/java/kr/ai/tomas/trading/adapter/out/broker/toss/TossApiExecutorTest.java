package kr.ai.tomas.trading.adapter.out.broker.toss;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.ResourceAccessException;

import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class TossApiExecutorTest {

	private final TossApiExecutor apiExecutor = new TossApiExecutor(new TossErrorTranslator());

	/**
	 * 정상 응답의 본문을 그대로 반환하는지 검증합니다.
	 */
	@Test
	void 토스증권이_정상_응답하면_응답_본문을_반환한다() {
		/* given */
		final String expectedBody = "body";
		log.info("Testing toss api execution. expectedBody={}", expectedBody);

		/* when */
		final String result = apiExecutor.execute(() -> ResponseEntity.ok(expectedBody));

		/* then */
		assertThat(result).isEqualTo(expectedBody);
	}

	/**
	 * 호출 실패 예외를 트레이딩 예외로 변환하는지 검증합니다.
	 */
	@Test
	void 토스증권이_오류를_응답하면_트레이딩_예외로_변환한다() {
		/* given */
		log.info("Testing toss api failure. status={}", HttpStatus.UNAUTHORIZED.value());

		/* when */
		/* then */
		assertThatThrownBy(() -> apiExecutor.execute(() -> {
			throw HttpClientErrorException.create(HttpStatus.UNAUTHORIZED, "Unauthorized", null, null, null);
		}))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.TOSS_AUTHENTICATION_FAILED.getCode());
	}

	/**
	 * 연결 실패도 트레이딩 예외로 변환하는지 검증합니다.
	 */
	@Test
	void 토스증권_연결에_실패하면_트레이딩_예외로_변환한다() {
		/* given */
		log.info("Testing toss api connection failure.");

		/* when */
		/* then */
		assertThatThrownBy(() -> apiExecutor.execute(() -> {
			throw new ResourceAccessException("connection timed out");
		}))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.TOSS_API_CALL_FAILED.getCode());
	}

	/**
	 * 응답 본문이 없으면 널 예외가 발생하는지 검증합니다.
	 */
	@Test
	void 응답_본문이_없으면_널_예외가_발생한다() {
		/* given */
		log.info("Testing toss api empty body.");

		/* when */
		/* then */
		assertThatThrownBy(() -> apiExecutor.execute(() -> ResponseEntity.ok().build()))
			.isInstanceOf(NullPointerException.class);
	}
}
