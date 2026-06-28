package kr.ai.tomas.trading.adapter.out.broker.toss.account;

import java.util.Objects;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Client
public class TossAccountClient {
	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;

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