package kr.ai.tomas.trading.adapter.out.broker.toss.sellablequantity;

import static kr.ai.tomas.trading.adapter.out.broker.toss.config.TossRestTemplateConfig.*;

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
public class TossSellableQuantityClient {
	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;
	private final TossRequestFactory requestFactory;
	private final TossApiExecutor apiExecutor;

	/**
	 * 토스증권 매도 가능 수량 조회 Client를 생성합니다.
	 *
	 * @param restTemplate 토스증권 조회 전용 RestTemplate
	 * @param properties 토스증권 연동 설정
	 * @param requestFactory 토스증권 요청 엔티티 팩토리
	 * @param apiExecutor 토스증권 API 호출 실행기
	 */
	public TossSellableQuantityClient(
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
	 * 토스증권 API를 호출해 지정한 계좌의 종목별 매도 가능 수량을 조회합니다.
	 *
	 * @param request 토스증권 인증과 계좌 조회 조건
	 * @return 토스증권 매도 가능 수량 조회 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 * @throws kr.ai.tomas.trading.domain.exception.TradingException 토스증권 API 호출이 실패한 경우
	 */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossSellableQuantityResponse findSellableQuantity(final TossSellableQuantityRequest request) {
		final String uri = UriComponentsBuilder
			.fromUriString(properties.getBaseUrl() + properties.getFindSellableQuantityPath())
			.queryParam("symbol", request.symbol().value())
			.toUriString();

		return apiExecutor.execute(() -> restTemplate.exchange(
			uri,
			HttpMethod.GET,
			requestFactory.accountScoped(request.accessToken(), request.accountSequence()),
			TossSellableQuantityResponse.class
		));
	}
}
