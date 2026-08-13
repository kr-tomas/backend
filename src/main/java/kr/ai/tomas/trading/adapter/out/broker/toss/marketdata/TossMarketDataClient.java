package kr.ai.tomas.trading.adapter.out.broker.toss.marketdata;

import static kr.ai.tomas.trading.adapter.out.broker.toss.config.TossRestTemplateConfig.*;

import java.util.stream.Collectors;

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
import kr.ai.tomas.trading.application.command.MarketDataCommand;
import kr.ai.tomas.trading.domain.Symbol;

/** 토스증권 시세 정보 API Client입니다. */
@Client
public class TossMarketDataClient {
	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;
	private final TossRequestFactory requestFactory;
	private final TossApiExecutor apiExecutor;

	public TossMarketDataClient(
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

	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossPricesResponse findPrices(final String accessToken, final MarketDataCommand.Prices command) {
		final String symbols = command.symbols().stream().map(Symbol::value).collect(Collectors.joining(","));
		return get(properties.getFindPricesPath(), "symbols", symbols, accessToken, TossPricesResponse.class);
	}

	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossCandlesResponse findCandles(final String accessToken, final MarketDataCommand.Candles command) {
		final String uri = UriComponentsBuilder
			.fromUriString(properties.getBaseUrl() + properties.getFindCandlesPath())
			.queryParam("symbol", command.symbol().value())
			.queryParam("interval", command.interval().code())
			.queryParam("count", command.count())
			.queryParam("adjusted", command.adjusted())
			.toUriString()
			+ (command.before() == null ? "" : "&before=" + command.before().toString().replace("+", "%2B"));
		return exchange(uri, accessToken, TossCandlesResponse.class);
	}

	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossTradesResponse findTrades(final String accessToken, final MarketDataCommand.Trades command) {
		final String uri = UriComponentsBuilder
			.fromUriString(properties.getBaseUrl() + properties.getFindTradesPath())
			.queryParam("symbol", command.symbol().value())
			.queryParam("count", command.count())
			.toUriString();
		return exchange(uri, accessToken, TossTradesResponse.class);
	}

	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossOrderbookResponse findOrderbook(final String accessToken, final MarketDataCommand.Orderbook command) {
		return get(properties.getFindOrderBookPath(), "symbol", command.symbol().value(), accessToken,
			TossOrderbookResponse.class);
	}

	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossPriceLimitsResponse findPriceLimits(final String accessToken, final MarketDataCommand.PriceLimits command) {
		return get(properties.getFindPriceLimitsPath(), "symbol", command.symbol().value(), accessToken,
			TossPriceLimitsResponse.class);
	}

	private <T> T get(
		final String path,
		final String parameter,
		final String value,
		final String accessToken,
		final Class<T> responseType
	) {
		final String uri = UriComponentsBuilder.fromUriString(properties.getBaseUrl() + path)
			.queryParam(parameter, value)
			.toUriString();
		return exchange(uri, accessToken, responseType);
	}

	private <T> T exchange(final String uri, final String accessToken, final Class<T> responseType) {
		return apiExecutor.execute(() -> restTemplate.exchange(
			uri, HttpMethod.GET, requestFactory.authorized(accessToken), responseType));
	}
}
