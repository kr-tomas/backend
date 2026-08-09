package kr.ai.tomas.trading.adapter.out.broker.toss.asset;

import static kr.ai.tomas.trading.adapter.out.broker.toss.config.TossApiHeaders.*;

import java.util.Objects;
import java.util.Optional;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import kr.ai.tomas.common.annotation.Client;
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
	 * @param accessToken 토스증권 API 인증에 사용할 액세스 토큰
	 * @param accountSequence 조회할 계좌 순번
	 * @param symbol 선택적으로 조회할 종목 심볼
	 * @return 토스증권 보유 주식 조회 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 */
	public TossHoldingAssetsResponse findHoldingAssets(
		final String accessToken,
		final int accountSequence,
		final String symbol
	) {
		String uri = UriComponentsBuilder
			.fromUriString(properties.getBaseUrl() + properties.getFindAssetPath())
			.queryParamIfPresent("symbol", Optional.ofNullable(symbol))
			.toUriString();

		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(accessToken);
		headers.set(ACCOUNT_HEADER, String.valueOf(accountSequence));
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
