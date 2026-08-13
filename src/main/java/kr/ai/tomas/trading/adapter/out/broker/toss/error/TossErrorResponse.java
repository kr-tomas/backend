package kr.ai.tomas.trading.adapter.out.broker.toss.error;

import java.util.Map;

/**
 * 토스증권 API가 4xx, 5xx 응답으로 내려주는 공통 오류 본문입니다.
 *
 * @param error 오류 상세
 */
public record TossErrorResponse(TossApiError error) {
	/**
	 * 오류 코드 문자열을 반환합니다.
	 *
	 * @return 오류 코드이며 본문에 없으면 {@code null}
	 */
	public String errorCode() {
		return error == null ? null : error.code();
	}

	/**
	 * 토스증권 오류 상세입니다.
	 *
	 * @param requestId 토스증권 요청 식별자
	 * @param code {@code order-not-found} 형태의 오류 코드
	 * @param message 오류 메시지
	 * @param data 오류 부가 정보
	 */
	public record TossApiError(String requestId, String code, String message, Map<String, Object> data) {
	}
}
