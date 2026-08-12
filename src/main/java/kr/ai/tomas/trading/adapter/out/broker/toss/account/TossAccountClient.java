package kr.ai.tomas.trading.adapter.out.broker.toss.account;

import static kr.ai.tomas.trading.adapter.out.broker.toss.config.TossRestTemplateConfig.*;

import java.util.Objects;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossRequestFactory;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;

@Client
public class TossAccountClient {
	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;
	private final TossRequestFactory requestFactory;
	private final TossErrorTranslator errorTranslator;

	/**
	 * 토스증권 계좌 조회 Client를 생성합니다.
	 *
	 * @param restTemplate 토스증권 조회 전용 RestTemplate
	 * @param properties 토스증권 연동 설정
	 * @param requestFactory 토스증권 요청 엔티티 팩토리
	 * @param errorTranslator 토스증권 오류 변환기
	 */
	public TossAccountClient(
		@Qualifier(QUERY_REST_TEMPLATE) final RestTemplate restTemplate,
		final TossBrokerProperties properties,
		final TossRequestFactory requestFactory,
		final TossErrorTranslator errorTranslator
	) {
		this.restTemplate = restTemplate;
		this.properties = properties;
		this.requestFactory = requestFactory;
		this.errorTranslator = errorTranslator;
	}

	/**
	 * 액세스 토큰을 사용해 토스증권 계좌 목록을 조회합니다.
	 *
	 * @param accessToken 토스증권 API 인증에 사용할 액세스 토큰
	 * @return 토스증권 계좌 조회 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 * @throws kr.ai.tomas.trading.domain.exception.TradingException 토스증권 API 호출이 실패한 경우
	 */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossAccountsResponse findAccounts(final String accessToken) {
		try {
			final ResponseEntity<TossAccountsResponse> responseEntity = restTemplate.exchange(
				properties.getBaseUrl() + properties.getFindAccountsPath(),
				HttpMethod.GET,
				requestFactory.authorized(accessToken),
				TossAccountsResponse.class
			);

			return Objects.requireNonNull(responseEntity.getBody());
		} catch (RestClientException exception) {
			throw errorTranslator.translate(exception);
		}
	}
}
