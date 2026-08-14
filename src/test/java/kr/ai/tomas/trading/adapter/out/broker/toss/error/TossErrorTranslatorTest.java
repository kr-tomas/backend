package kr.ai.tomas.trading.adapter.out.broker.toss.error;

import static org.assertj.core.api.Assertions.*;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.springframework.http.HttpStatus;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class TossErrorTranslatorTest {
	private final TossErrorTranslator tossErrorTranslator = new TossErrorTranslator();

	/**
	 * 응답 본문의 오류 코드를 우선해 트레이딩 오류 코드로 변환하는지 검증합니다.
	 */
	@Test
	void 응답_본문에_등록된_오류_코드가_있으면_해당_오류_코드로_변환한다() {
		/* given */
		String body = """
			{"error":{"requestId":"req-1","code":"order-not-found","message":"주문 없음"}}
			""";
		RestClientResponseException exception = 오류_응답을_생성한다(HttpStatus.NOT_FOUND, body);
		log.info("응답 본문 기반 오류 변환을 테스트합니다. status={}", HttpStatus.NOT_FOUND.value());

		/* when */
		TradingException actual = tossErrorTranslator.translate(exception);

		/* then */
		assertThat(actual.getCode()).isEqualTo(TradingErrorCode.ORDER_NOT_FOUND.getCode());
		assertThat(actual).hasCause(exception);
	}

	/**
	 * 대문자와 공백이 포함된 오류 코드도 정규화해 변환하는지 검증합니다.
	 */
	@Test
	void 오류_코드에_공백과_대문자가_있어도_정규화해_변환한다() {
		/* given */
		String body = """
			{"error":{"code":" RATE-LIMIT-EXCEEDED "}}
			""";
		RestClientResponseException exception = 오류_응답을_생성한다(HttpStatus.TOO_MANY_REQUESTS, body);
		log.info("오류 코드 정규화를 테스트합니다. status={}", HttpStatus.TOO_MANY_REQUESTS.value());

		/* when */
		TradingException actual = tossErrorTranslator.translate(exception);

		/* then */
		assertThat(actual.getCode()).isEqualTo(TradingErrorCode.TOSS_RATE_LIMIT_EXCEEDED.getCode());
	}

	@Test
	void 정정할_수_없는_주문_오류를_변환한다() {
		final String body = """
			{"error":{"code":"already-modified"}}
			""";

		final TradingException actual = tossErrorTranslator.translate(
			오류_응답을_생성한다(HttpStatus.BAD_REQUEST, body));

		assertThat(actual.getCode()).isEqualTo(TradingErrorCode.ORDER_AMENDMENT_NOT_ALLOWED.getCode());
	}

	/**
	 * 등록되지 않은 오류 코드나 파싱 불가 본문은 HTTP 상태 코드로 변환하는지 검증합니다.
	 *
	 * @param statusCode HTTP 상태 코드
	 * @param body 응답 본문
	 * @param expectedErrorCode 기대하는 트레이딩 오류 코드 이름
	 */
	@ParameterizedTest
	@CsvSource({
		"401,'',TOSS_AUTHENTICATION_FAILED",
		"403,'not-json',TOSS_AUTHENTICATION_FAILED",
		"400,'null',TOSS_API_REQUEST_REJECTED",
		"429,'{}',TOSS_RATE_LIMIT_EXCEEDED",
		"400,'{\"error\":{\"code\":\"unknown-code\"}}',TOSS_API_REQUEST_REJECTED",
		"409,'{\"error\":null}',TOSS_API_REQUEST_REJECTED",
		"422,'{\"error\":{}}',TOSS_API_REQUEST_REJECTED",
		"500,'{}',TOSS_API_CALL_FAILED"
	})
	void 등록되지_않은_오류_코드는_HTTP_상태_코드로_변환한다(
		final int statusCode,
		final String body,
		final TradingErrorCode expectedErrorCode
	) {
		/* given */
		RestClientResponseException exception = 오류_응답을_생성한다(HttpStatus.valueOf(statusCode), body);
		log.info("상태 코드 기반 오류 변환을 테스트합니다. status={}", statusCode);

		/* when */
		TradingException actual = tossErrorTranslator.translate(exception);

		/* then */
		assertThat(actual.getCode()).isEqualTo(expectedErrorCode.getCode());
	}

	/**
	 * 응답을 받지 못한 호출 실패는 API 호출 실패로 변환하는지 검증합니다.
	 */
	@Test
	void 응답을_받지_못한_호출_실패는_API_호출_실패로_변환한다() {
		/* given */
		ResourceAccessException exception = new ResourceAccessException("connection timed out");
		log.info("응답 없는 호출 실패 변환을 테스트합니다.");

		/* when */
		TradingException actual = tossErrorTranslator.translate(exception);

		/* then */
		assertThat(actual.getCode()).isEqualTo(TradingErrorCode.TOSS_API_CALL_FAILED.getCode());
		assertThat(actual).hasCause(exception);
	}

	/**
	 * 테스트에 사용할 토스증권 오류 응답 예외를 생성합니다.
	 *
	 * @param status HTTP 상태
	 * @param body 응답 본문
	 * @return 오류 응답 예외
	 */
	private RestClientResponseException 오류_응답을_생성한다(final HttpStatus status, final String body) {
		if (status.is5xxServerError()) {
			return HttpServerErrorException.create(
				status,
				status.getReasonPhrase(),
				null,
				body.getBytes(StandardCharsets.UTF_8),
				StandardCharsets.UTF_8
			);
		}
		return HttpClientErrorException.create(
			status,
			status.getReasonPhrase(),
			null,
			body.getBytes(StandardCharsets.UTF_8),
			StandardCharsets.UTF_8
		);
	}
}
