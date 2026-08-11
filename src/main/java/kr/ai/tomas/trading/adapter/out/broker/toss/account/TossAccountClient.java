package kr.ai.tomas.trading.adapter.out.broker.toss.account;

import java.util.Objects;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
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
public class TossAccountClient {
	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;

	/**
	 * 액세스 토큰을 사용해 토스증권 계좌 목록을 조회합니다.
	 *
	 * @param accessToken 토스증권 API 인증에 사용할 액세스 토큰
	 * @return 토스증권 계좌 조회 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossAccountsResponse findAccounts(
		String accessToken
	) {
		HttpHeaders headers = new HttpHeaders();
		headers.set("Authorization", "Bearer " + accessToken);
		HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

		ResponseEntity<TossAccountsResponse> responseEntity = restTemplate.exchange(
			properties.getBaseUrl() + properties.getFindAccountsPath(),
			HttpMethod.GET,
			requestEntity,
			TossAccountsResponse.class
		);

		return Objects.requireNonNull(responseEntity.getBody());
	}
}
