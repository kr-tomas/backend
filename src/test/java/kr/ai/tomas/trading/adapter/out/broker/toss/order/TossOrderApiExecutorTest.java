package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.nio.charset.StandardCharsets;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpClientErrorException;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.ResourceAccessException;
import org.springframework.web.client.RestClientResponseException;

import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

class TossOrderApiExecutorTest {
	private final TossErrorTranslator errorTranslator = new TossErrorTranslator();
	private final TossOrderApiExecutor executor = new TossOrderApiExecutor(errorTranslator);

	@Test
	void 정상_응답이면_응답_본문을_그대로_반환한다() {
		/* given */
		final String body = "order-accepted";

		/* when */
		final String actual = executor.execute(() -> ResponseEntity.ok(body));

		/* then */
		assertThat(actual).isEqualTo(body);
	}

	@Test
	void 응답을_받지_못하면_결과_불확실로_처리한다() {
		/* given */
		final ResourceAccessException timeout = new ResourceAccessException("read timed out");

		/* when, then */
		assertThatThrownBy(() -> executor.execute(() -> {
			throw timeout;
		}))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_RESULT_UNCERTAIN.getCode());
	}

	@Test
	void 서버_오류_응답이면_결과_불확실로_처리한다() {
		/* given */
		final RestClientResponseException serverError = 오류_응답을_생성한다(HttpStatus.INTERNAL_SERVER_ERROR, "{}");

		/* when, then */
		assertThatThrownBy(() -> executor.execute(() -> {
			throw serverError;
		}))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_RESULT_UNCERTAIN.getCode());
	}

	@Test
	void 증권사가_명확히_거부한_응답은_오류_코드로_변환해_위임한다() {
		/* given */
		final String body = """
			{"error":{"code":"duplicate-client-order-id"}}
			""";
		final RestClientResponseException rejected = 오류_응답을_생성한다(HttpStatus.CONFLICT, body);

		/* when, then */
		assertThatThrownBy(() -> executor.execute(() -> {
			throw rejected;
		}))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.DUPLICATE_ORDER_REQUEST.getCode());
	}

	@Test
	void 그_외_호출_실패는_기존_변환기로_위임한다() {
		/* given */
		final TossErrorTranslator mockTranslator = mock(TossErrorTranslator.class);
		final TossOrderApiExecutor executorWithMock = new TossOrderApiExecutor(mockTranslator);
		final IllegalStateException unexpected = new IllegalStateException("unexpected");
		final org.springframework.web.client.RestClientException wrapped =
			new org.springframework.web.client.RestClientException("serialization failed", unexpected);
		when(mockTranslator.translate(wrapped))
			.thenReturn(new TradingException(TradingErrorCode.TOSS_API_CALL_FAILED, wrapped));

		/* when, then */
		assertThatThrownBy(() -> executorWithMock.execute(() -> {
			throw wrapped;
		}))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.TOSS_API_CALL_FAILED.getCode());
	}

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
