package kr.ai.tomas.trading.adapter.out.broker.toss.exchangerate;

import static kr.ai.tomas.trading.adapter.out.broker.toss.config.TossRestTemplateConfig.*;

import java.util.Optional;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossApiExecutor;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossRequestFactory;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;

@Client
public class TossExchangeRateClient {
	private static final String BASE_CURRENCY_PARAMETER = "baseCurrency";
	private static final String QUOTE_CURRENCY_PARAMETER = "quoteCurrency";
	private static final String DATE_TIME_PARAMETER = "dateTime";

	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;
	private final TossRequestFactory requestFactory;
	private final TossApiExecutor apiExecutor;

	/**
	 * 토스증권 환율 조회 Client를 생성합니다.
	 *
	 * @param restTemplate 토스증권 조회 전용 RestTemplate
	 * @param properties 토스증권 연동 설정
	 * @param requestFactory 토스증권 요청 엔티티 팩토리
	 * @param apiExecutor 토스증권 API 호출 실행기
	 */
	public TossExchangeRateClient(
		@Qualifier(QUERY_REST_TEMPLATE) final RestTemplate restTemplate,
		final TossBrokerProperties properties,
		final TossRequestFactory requestFactory,
		final TossApiExecutor apiExecutor
	) {
		this.restTemplate = restTemplate;
		this.properties = properties;
		this.requestFactory = requestFactory;
		this.apiExecutor = apiExecutor;
	}

	/**
	 * 토스증권 API를 호출해 두 통화 사이의 환율을 조회합니다.
	 *
	 * @param request 토스증권 인증과 환율 조회 조건
	 * @return 토스증권 환율 조회 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 * @throws kr.ai.tomas.trading.domain.exception.TradingException 토스증권 API 호출이 실패한 경우
	 */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossExchangeRateResponse findExchangeRate(final TossExchangeRateRequest request) {
		final String uri = UriComponentsBuilder
			.fromUriString(properties.getBaseUrl() + properties.getFindExchangeRatePath())
			.queryParam(BASE_CURRENCY_PARAMETER, request.baseCurrency())
			.queryParam(QUOTE_CURRENCY_PARAMETER, request.quoteCurrency())
			.queryParamIfPresent(DATE_TIME_PARAMETER, Optional.ofNullable(request.dateTime()))
			.toUriString();

		return apiExecutor.execute(() -> restTemplate.exchange(
			uri,
			HttpMethod.GET,
			requestFactory.authorized(request.accessToken()),
			TossExchangeRateResponse.class
		));
	}
}
