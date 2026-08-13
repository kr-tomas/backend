package kr.ai.tomas.trading.adapter.out.broker.toss.stock;

import static kr.ai.tomas.trading.adapter.out.broker.toss.config.TossRestTemplateConfig.*;

import java.util.Optional;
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
import kr.ai.tomas.trading.application.command.StockCommand;
import kr.ai.tomas.trading.domain.Symbol;

/** 토스증권 종목 정보 API Client입니다. */
@Client
public class TossStockClient {
	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;
	private final TossRequestFactory requestFactory;
	private final TossApiExecutor apiExecutor;

	public TossStockClient(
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
	public TossStocksResponse findStocks(final String accessToken, final StockCommand.Stocks command) {
		final String symbols = command.symbols().stream().map(Symbol::value).collect(Collectors.joining(","));
		final String uri = UriComponentsBuilder
			.fromUriString(properties.getBaseUrl() + properties.getFindStocksPath())
			.queryParam("symbols", symbols)
			.toUriString();
		return exchange(uri, accessToken, TossStocksResponse.class);
	}

	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossAllStocksResponse findAllStocks(final String accessToken, final StockCommand.AllStocks command) {
		final String uri = UriComponentsBuilder
			.fromUriString(properties.getBaseUrl() + properties.getFindAllStocksPath())
			.queryParam("market", command.market())
			.queryParamIfPresent("status", Optional.ofNullable(command.status()))
			.queryParamIfPresent("securityType", Optional.ofNullable(command.securityType()))
			.queryParamIfPresent("commonShare", Optional.ofNullable(command.commonShare()))
			.toUriString();
		return exchange(uri, accessToken, TossAllStocksResponse.class);
	}

	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossStockWarningsResponse findWarnings(final String accessToken, final StockCommand.Warnings command) {
		final String uri = UriComponentsBuilder
			.fromUriString(properties.getBaseUrl() + properties.getFindStockWarningsPath())
			.buildAndExpand(command.symbol().value())
			.toUriString();
		return exchange(uri, accessToken, TossStockWarningsResponse.class);
	}

	private <T> T exchange(final String uri, final String accessToken, final Class<T> responseType) {
		return apiExecutor.execute(() -> restTemplate.exchange(
			uri, HttpMethod.GET, requestFactory.authorized(accessToken), responseType));
	}
}
