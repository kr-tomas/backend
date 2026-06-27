package kr.ai.tomas.trading.adapter.out.broker.toss.auth;

import java.util.Objects;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.util.LinkedMultiValueMap;
import org.springframework.util.MultiValueMap;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import lombok.RequiredArgsConstructor;

@RequiredArgsConstructor
@Client
public class TossBrokerAuthTokenClient {
	private static final String GRANT_TYPE = "client_credentials";

	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;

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