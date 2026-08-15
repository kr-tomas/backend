package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import static kr.ai.tomas.trading.adapter.out.broker.toss.config.TossRestTemplateConfig.*;

import org.springframework.beans.factory.annotation.Qualifier;
import org.springframework.http.HttpMethod;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossAccountScopedRequest;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossRequestFactory;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;

@Client
public class TossOrderClient {
	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;
	private final TossRequestFactory requestFactory;
	private final TossOrderApiExecutor apiExecutor;

	public TossOrderClient(
		@Qualifier(ORDER_REST_TEMPLATE) final RestTemplate restTemplate,
		final TossBrokerProperties properties,
		final TossRequestFactory requestFactory,
		final TossOrderApiExecutor apiExecutor
	) {
		this.restTemplate = restTemplate;
		this.properties = properties;
		this.requestFactory = requestFactory;
		this.apiExecutor = apiExecutor;
	}

	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossOrderResponse placeOrder(
		final TossAccountScopedRequest request,
		final TossOrderRequest body
	) {
		return apiExecutor.execute(() -> restTemplate.exchange(
			properties.getBaseUrl() + properties.getOrderPath(), HttpMethod.POST,
			requestFactory.jsonBody(request, body), TossOrderResponse.class));
	}

	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossOrderDetailsResponse findOrder(
		final TossAccountScopedRequest request,
		final String orderId
	) {
		return apiExecutor.execute(() -> restTemplate.exchange(
			properties.getBaseUrl() + properties.getFindOrderPath(), HttpMethod.GET,
			requestFactory.accountScoped(request.accessToken(), request.accountSequence()),
			TossOrderDetailsResponse.class, orderId));
	}

	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossOrderAmendmentResponse amendOrder(
		final TossAccountScopedRequest request,
		final String orderId,
		final TossOrderAmendmentRequest body
	) {
		return apiExecutor.execute(() -> restTemplate.exchange(
			properties.getBaseUrl() + properties.getModifyOrderPath(), HttpMethod.POST,
			requestFactory.jsonBody(request, body), TossOrderAmendmentResponse.class, orderId));
	}

	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossOrderCancellationResponse cancelOrder(
		final TossAccountScopedRequest request,
		final String orderId,
		final TossOrderCancellationRequest body
	) {
		return apiExecutor.execute(() -> restTemplate.exchange(
			properties.getBaseUrl() + properties.getCancelOrderPath(), HttpMethod.POST,
			requestFactory.jsonBody(request, body), TossOrderCancellationResponse.class, orderId));
	}
}
