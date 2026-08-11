package kr.ai.tomas.analysis.adapter.out.referencerates.usa;

import java.util.Objects;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.analysis.adapter.out.referencerates.config.NewYorkFedProperties;
import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.common.event.EventServiceCode;
import lombok.RequiredArgsConstructor;

@Client
@RequiredArgsConstructor
public class NewYorkFedClient {
	private final RestTemplate restTemplate;
	private final NewYorkFedProperties properties;

	/**
	 * 뉴욕 연준에서 최신 미국 기준금리를 조회합니다.
	 *
	 * @return 뉴욕 연준 기준금리 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.ANALYSIS, propagation = EventTracePropagation.REQUIRED)
	public NewYorkFedReferenceRatesResponse findReferenceRates() {
		final HttpHeaders headers = new HttpHeaders();
		headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
		final ResponseEntity<NewYorkFedReferenceRatesResponse> response = restTemplate.exchange(
			properties.getBaseUrl() + properties.getLatestReferenceRatesPath(),
			HttpMethod.GET,
			new HttpEntity<>(headers),
			NewYorkFedReferenceRatesResponse.class
		);
		return Objects.requireNonNull(response.getBody());
	}
}
