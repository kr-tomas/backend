package kr.ai.tomas.trading.adapter.out.broker.toss.asset;

import static kr.ai.tomas.trading.adapter.out.broker.toss.config.TossApiHeaders.*;

import java.util.Objects;
import java.util.Optional;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import lombok.RequiredArgsConstructor;

@Client
@RequiredArgsConstructor
public class TossAssetClient {
	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;

	/**
	 * 토스증권 API를 호출해 지정한 계좌의 보유 주식을 조회합니다.
	 *
	 * @param request 토스증권 인증과 계좌 조회 조건
	 * @return 토스증권 보유 주식 조회 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossHoldingAssetsResponse findHoldingAssets(final TossHoldingAssetsRequest request) {
		String uri = UriComponentsBuilder
			.fromUriString(properties.getBaseUrl() + properties.getFindAssetPath())
			.queryParamIfPresent("symbol", Optional.ofNullable(request.symbol()))
			.toUriString();

		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(request.accessToken());
		headers.set(ACCOUNT_HEADER, String.valueOf(request.accountSequence()));
		HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

		ResponseEntity<TossHoldingAssetsResponse> responseEntity = restTemplate.exchange(
			uri,
			HttpMethod.GET,
			requestEntity,
			TossHoldingAssetsResponse.class
		);

		return Objects.requireNonNull(responseEntity.getBody());
	}
}
