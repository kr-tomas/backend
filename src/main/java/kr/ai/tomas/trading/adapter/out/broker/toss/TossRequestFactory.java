package kr.ai.tomas.trading.adapter.out.broker.toss;

import static kr.ai.tomas.trading.adapter.out.broker.toss.config.TossApiHeaders.*;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;

/**
 * 토스증권 API 호출에 필요한 인증 헤더와 계좌 헤더를 조립합니다.
 *
 * <p>Client 마다 반복되던 {@link HttpHeaders} 구성을 한곳으로 모아 헤더 이름과 형식이 어긋나지 않도록 합니다.
 * 재시도와 이벤트 추적은 각 Client 메서드에 남겨 두어 호출 단위 이력이 유지됩니다.
 */
@Component
public class TossRequestFactory {
	/**
	 * 액세스 토큰만 사용하는 요청 엔티티를 생성합니다.
	 *
	 * @param accessToken 토스증권 액세스 토큰
	 * @return 인증 헤더만 담은 요청 엔티티
	 */
	public HttpEntity<Void> authorized(final String accessToken) {
		return new HttpEntity<>(authorizedHeaders(accessToken));
	}

	/**
	 * 액세스 토큰과 계좌 순번을 사용하는 요청 엔티티를 생성합니다.
	 *
	 * @param accessToken 토스증권 액세스 토큰
	 * @param accountSequence 계좌 순번
	 * @return 인증 헤더와 계좌 헤더를 담은 요청 엔티티
	 */
	public HttpEntity<Void> accountScoped(final String accessToken, final int accountSequence) {
		return new HttpEntity<>(accountScopedHeaders(accessToken, accountSequence));
	}

	/**
	 * 계좌 기반 JSON 본문 요청 엔티티를 생성합니다.
	 *
	 * @param request 인증 정보와 계좌 순번을 담은 요청 조건
	 * @param body 전송할 JSON 본문
	 * @param <T> 본문 타입
	 * @return 인증 헤더, 계좌 헤더와 본문을 담은 요청 엔티티
	 */
	public <T> HttpEntity<T> jsonBody(final TossAccountScopedRequest request, final T body) {
		final HttpHeaders headers = accountScopedHeaders(request.accessToken(), request.accountSequence());
		headers.setContentType(MediaType.APPLICATION_JSON);
		return new HttpEntity<>(body, headers);
	}

	/**
	 * 인증 헤더만 담은 헤더를 생성합니다.
	 *
	 * @param accessToken 토스증권 액세스 토큰
	 * @return 인증 헤더
	 */
	private HttpHeaders authorizedHeaders(final String accessToken) {
		final HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(accessToken);
		return headers;
	}

	/**
	 * 인증 헤더와 계좌 헤더를 담은 헤더를 생성합니다.
	 *
	 * @param accessToken 토스증권 액세스 토큰
	 * @param accountSequence 계좌 순번
	 * @return 인증 헤더와 계좌 헤더
	 */
	private HttpHeaders accountScopedHeaders(final String accessToken, final int accountSequence) {
		final HttpHeaders headers = authorizedHeaders(accessToken);
		headers.set(ACCOUNT_HEADER, String.valueOf(accountSequence));
		return headers;
	}
}
