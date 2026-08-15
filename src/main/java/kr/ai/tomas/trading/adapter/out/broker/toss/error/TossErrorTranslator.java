package kr.ai.tomas.trading.adapter.out.broker.toss.error;

import static kr.ai.tomas.trading.domain.exception.TradingErrorCode.*;

import java.util.Locale;
import java.util.Map;

import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestClientResponseException;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import tools.jackson.core.JacksonException;
import tools.jackson.databind.DeserializationFeature;
import tools.jackson.databind.ObjectMapper;
import tools.jackson.databind.json.JsonMapper;

/**
 * 토스증권 API 오류를 프로젝트의 9자리 오류 코드를 가진 {@link TradingException}으로 변환합니다.
 *
 * <p>본문의 {@code error.code}를 우선 사용하고, 등록되지 않은 코드나 본문 파싱 실패는 HTTP 상태 코드로 대체합니다.
 * 원인 예외를 그대로 보존하므로 재시도 판정이 사용하는 HTTP 상태 코드 탐색은 변환 이후에도 동작합니다.
 */
@Component
public class TossErrorTranslator {
	private static final ObjectMapper OBJECT_MAPPER = JsonMapper.builder()
		.disable(DeserializationFeature.FAIL_ON_UNKNOWN_PROPERTIES)
		.build();

	private static final Map<String, TradingErrorCode> ERROR_CODES = Map.ofEntries(
		Map.entry("unauthorized", TOSS_AUTHENTICATION_FAILED),
		Map.entry("invalid-token", TOSS_AUTHENTICATION_FAILED),
		Map.entry("token-expired", TOSS_AUTHENTICATION_FAILED),
		Map.entry("rate-limit-exceeded", TOSS_RATE_LIMIT_EXCEEDED),
		Map.entry("too-many-requests", TOSS_RATE_LIMIT_EXCEEDED),
		Map.entry("symbol-not-found", UNSUPPORTED_SYMBOL),
		Map.entry("stock-not-found", STOCK_NOT_FOUND),
		Map.entry("account-not-found", ACCOUNT_NOT_FOUND),
		Map.entry("order-not-found", ORDER_NOT_FOUND),
		Map.entry("order-already-filled", ORDER_ALREADY_FILLED),
		Map.entry("order-already-completed", ORDER_ALREADY_FILLED),
		Map.entry("already-canceled", ORDER_AMENDMENT_NOT_ALLOWED),
		Map.entry("already-modified", ORDER_AMENDMENT_NOT_ALLOWED),
		Map.entry("already-processing", ORDER_AMENDMENT_NOT_ALLOWED),
		Map.entry("already-rejected", ORDER_AMENDMENT_NOT_ALLOWED),
		Map.entry("modify-restricted", ORDER_AMENDMENT_NOT_ALLOWED),
		Map.entry("duplicate-client-order-id", DUPLICATE_ORDER_REQUEST),
		Map.entry("high-value-order-confirmation-required", ORDER_CONFIRM_HIGH_VALUE_REQUIRED),
		Map.entry("order-amount-limit-exceeded", ORDER_MAX_AMOUNT_EXCEEDED),
		Map.entry("order-outside-regular-hours", ORDER_OUTSIDE_REGULAR_HOURS),
		Map.entry("us-modify-quantity-not-supported", ORDER_REQUEST_INVALID),
		Map.entry("invalid-order-request", ORDER_REQUEST_INVALID),
		Map.entry("conditional-order-not-found", CONDITIONAL_ORDER_NOT_FOUND),
		Map.entry("exchange-rate-not-found", EXCHANGE_RATE_NOT_FOUND),
		Map.entry("invalid-request", UNSUPPORTED_CURRENCY)
	);

	/**
	 * 토스증권 호출 실패 예외를 트레이딩 예외로 변환합니다.
	 *
	 * @param exception 토스증권 호출에서 발생한 예외
	 * @return 9자리 오류 코드를 가진 트레이딩 예외
	 */
	public TradingException translate(final RestClientException exception) {
		if (exception instanceof RestClientResponseException responseException) {
			return new TradingException(resolveErrorCode(responseException), exception);
		}
		return new TradingException(TOSS_API_CALL_FAILED, exception);
	}

	/**
	 * 응답 본문과 HTTP 상태 코드로 트레이딩 오류 코드를 결정합니다.
	 *
	 * @param exception 토스증권 오류 응답 예외
	 * @return 트레이딩 오류 코드
	 */
	private TradingErrorCode resolveErrorCode(final RestClientResponseException exception) {
		final TradingErrorCode mappedErrorCode = ERROR_CODES.get(parseErrorCode(exception));
		if (mappedErrorCode != null) {
			return mappedErrorCode;
		}
		return fallbackErrorCode(exception.getStatusCode().value());
	}

	/**
	 * 오류 응답 본문에서 토스증권 오류 코드를 추출합니다.
	 *
	 * @param exception 토스증권 오류 응답 예외
	 * @return 소문자로 정규화한 오류 코드이며 추출하지 못하면 빈 문자열
	 */
	private String parseErrorCode(final RestClientResponseException exception) {
		try {
			final TossErrorResponse response =
				OBJECT_MAPPER.readValue(exception.getResponseBodyAsString(), TossErrorResponse.class);
			final String errorCode = response == null ? null : response.errorCode();
			return errorCode == null ? "" : errorCode.trim().toLowerCase(Locale.ROOT);
		} catch (JacksonException | IllegalArgumentException parseException) {
			return "";
		}
	}

	/**
	 * HTTP 상태 코드로 트레이딩 오류 코드를 대체 결정합니다.
	 *
	 * @param statusCode HTTP 상태 코드
	 * @return 트레이딩 오류 코드
	 */
	private TradingErrorCode fallbackErrorCode(final int statusCode) {
		return switch (statusCode) {
			case 401, 403 -> TOSS_AUTHENTICATION_FAILED;
			case 429 -> TOSS_RATE_LIMIT_EXCEEDED;
			case 400, 409, 422 -> TOSS_API_REQUEST_REJECTED;
			default -> TOSS_API_CALL_FAILED;
		};
	}
}
