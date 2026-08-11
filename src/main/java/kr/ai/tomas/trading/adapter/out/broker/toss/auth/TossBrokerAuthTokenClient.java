package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import java.util.Objects;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Client
public class TossBrokerAuthTokenClient {
	private static final String GRANT_TYPE = "client_credentials";

	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;

	/**
	 * 클라이언트 자격 증명 방식으로 토스증권 액세스 토큰을 요청합니다.
	 *
	 * @param clientId 토스증권 API 클라이언트 식별자
	 * @param clientSecret 토스증권 API 클라이언트 비밀키
	 * @return 토스증권 토큰 발급 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossIssueAuthTokenResponse issue(
		final String clientId,
		final String clientSecret
	) {
		HttpHeaders headers = new HttpHeaders();
		headers.setContentType(MediaType.APPLICATION_FORM_URLENCODED);

		MultiValueMap<String, String> body = new LinkedMultiValueMap<>();
		body.add("grant_type", GRANT_TYPE);
		body.add("client_id", clientId);
		body.add("client_secret", clientSecret);

		HttpEntity<MultiValueMap<String, String>> requestEntity =
			new HttpEntity<>(body, headers);

		ResponseEntity<TossIssueAuthTokenResponse> responseEntity = restTemplate.postForEntity(
			properties.getBaseUrl() + properties.getIssueTokenPath(),
			requestEntity,
			TossIssueAuthTokenResponse.class
		);

		return Objects.requireNonNull(responseEntity.getBody());
	}
}
