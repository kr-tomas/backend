package kr.ai.tomas.trading.adapter.out.broker.toss.balance;

import static kr.ai.tomas.trading.adapter.out.broker.toss.config.TossApiHeaders.*;

import java.util.Objects;

import org.springframework.http.HttpEntity;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.domain.type.Currency;
import lombok.RequiredArgsConstructor;

@Client
@RequiredArgsConstructor
public class TossBalanceClient {

	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;

	/**
	 * 토스증권 API를 호출해 지정한 계좌의 매수 가능 금액을 조회합니다.
	 *
	 * @param accessToken 토스증권 API 인증에 사용할 액세스 토큰
	 * @param accountSequence 조회할 계좌 순번
	 * @param currency 조회할 통화
	 * @return 토스증권 매수 가능 금액 조회 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 */
	public TossBalanceResponse findBalance(
		final String accessToken,
		final int accountSequence,
		final Currency currency
	) {
		String uri = UriComponentsBuilder
			.fromUriString(properties.getBaseUrl() + properties.getFindBuyingPowerPath())
			.queryParam("currency", currency.name())
			.toUriString();

		HttpHeaders headers = new HttpHeaders();
		headers.setBearerAuth(accessToken);
		headers.set(ACCOUNT_HEADER, String.valueOf(accountSequence));
		HttpEntity<Void> requestEntity = new HttpEntity<>(headers);

		ResponseEntity<TossBalanceResponse> responseEntity = restTemplate.exchange(
			uri,
			HttpMethod.GET,
			requestEntity,
			TossBalanceResponse.class
		);

		return Objects.requireNonNull(responseEntity.getBody());
	}
}
