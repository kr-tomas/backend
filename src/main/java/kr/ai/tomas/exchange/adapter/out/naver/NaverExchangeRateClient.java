package kr.ai.tomas.exchange.adapter.out.naver;

import static kr.ai.tomas.exchange.domain.exception.ExchangeErrorCode.*;

import java.net.URI;

import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.util.UriComponentsBuilder;

import kr.ai.tomas.common.annotation.Client;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.retry.annotation.RetryableOperation;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.exchange.adapter.out.naver.config.NaverExchangeRateProperties;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.domain.exception.ExchangeException;
import lombok.RequiredArgsConstructor;

@Client
@RequiredArgsConstructor
public class NaverExchangeRateClient {
	private final RestTemplate restTemplate;
	private final NaverExchangeRateProperties properties;

	/** 네이버 환율 계산기 API에서 환산 결과를 조회합니다. */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.EXCHANGE, propagation = EventTracePropagation.REQUIRED)
	public NaverExchangeRateResponse findExchangeRate(final FindExchangeRateCommand command) {
		final URI uri = UriComponentsBuilder.fromUriString(properties.getBaseUrl() + properties.getPath())
			.queryParam("key", "calculator")
			.queryParam("pkid", "141")
			.queryParam("q", "환율")
			.queryParam("where", "m")
			.queryParam("u1", "keb")
			.queryParam("u6", "standardUnit")
			.queryParam("u7", "0")
			.queryParam("u3", command.baseCurrency().name())
			.queryParam("u4", command.quoteCurrency().name())
			.queryParam("u8", "down")
			.queryParam("u2", command.amount().toPlainString())
			.encode()
			.build()
			.toUri();
		try {
			final NaverExchangeRateResponse response = restTemplate.getForObject(uri, NaverExchangeRateResponse.class);
			if (response == null) {
				throw new ExchangeException(EXCHANGE_RATE_RESPONSE_INVALID);
			}
			return response;
		} catch (RestClientException exception) {
			throw new ExchangeException(EXCHANGE_RATE_LOOKUP_FAILED, exception);
		}
	}
}
