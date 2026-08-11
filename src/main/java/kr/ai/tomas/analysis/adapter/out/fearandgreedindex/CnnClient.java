package kr.ai.tomas.analysis.adapter.out.fearandgreedindex;

import java.util.Objects;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.analysis.adapter.out.fearandgreedindex.config.CnnProperties;
import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.common.event.EventServiceCode;
import lombok.RequiredArgsConstructor;

/**
 * CNN 공포·탐욕 지수 API를 호출하는 외부 연동 Client입니다.
 *
 * @see <a href="https://edition.cnn.com/markets/fear-and-greed">CNN Fear &amp; Greed Index</a>
 */
@Client
@RequiredArgsConstructor
public class CnnClient {
	private static final String ACCEPT_LANGUAGE = "ko-KR,ko;q=0.9,en-US;q=0.8,en;q=0.7";

	private final RestTemplate restTemplate;
	private final CnnProperties properties;

	/**
	 * CNN에서 현재 공포·탐욕 지수를 조회합니다.
	 *
	 * @return CNN 공포·탐욕 지수 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.ANALYSIS, propagation = EventTracePropagation.REQUIRED)
	public CnnFearAndGreedIndexResponse findFearAndGreedIndex() {
		HttpHeaders headers = new HttpHeaders();
		headers.set(HttpHeaders.ACCEPT_LANGUAGE, ACCEPT_LANGUAGE);
		headers.setAccept(java.util.List.of(MediaType.APPLICATION_JSON));
		HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

		ResponseEntity<CnnFearAndGreedIndexResponse> responseEntity = restTemplate.exchange(
			properties.getBaseUrl() + properties.getFearAndGreedIndexPath(),
			HttpMethod.GET,
			requestEntity,
			CnnFearAndGreedIndexResponse.class
		);

		return Objects.requireNonNull(responseEntity.getBody());
	}
}
