package kr.ai.tomas.trading.adapter.out.broker.toss.market;

import static kr.ai.tomas.trading.adapter.out.broker.toss.config.TossRestTemplateConfig.*;

import java.time.LocalDate;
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
import kr.ai.tomas.trading.domain.type.Market;

@Client
public class TossMarketCalendarClient {
	private static final String BASE_DATE_PARAMETER = "date";

	private final RestTemplate restTemplate;
	private final TossBrokerProperties properties;
	private final TossRequestFactory requestFactory;
	private final TossApiExecutor apiExecutor;

	/**
	 * 토스증권 시장 캘린더 조회 Client를 생성합니다.
	 *
	 * @param restTemplate 토스증권 조회 전용 RestTemplate
	 * @param properties 토스증권 연동 설정
	 * @param requestFactory 토스증권 요청 엔티티 팩토리
	 * @param apiExecutor 토스증권 API 호출 실행기
	 */
	public TossMarketCalendarClient(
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
	 * 토스증권 API를 호출해 국내 시장 캘린더를 조회합니다.
	 *
	 * @param accessToken 토스증권 액세스 토큰
	 * @param baseDate 기준 일자, {@code null}이면 증권사가 현재 일자를 사용합니다
	 * @return 토스증권 국내 시장 캘린더 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 * @throws kr.ai.tomas.trading.domain.exception.TradingException 토스증권 API 호출이 실패한 경우
	 */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossKrMarketCalendarResponse findKrMarketCalendar(
		final String accessToken,
		final LocalDate baseDate
	) {
		return apiExecutor.execute(() -> restTemplate.exchange(
			marketCalendarUri(Market.KR, baseDate),
			HttpMethod.GET,
			requestFactory.authorized(accessToken),
			TossKrMarketCalendarResponse.class
		));
	}

	/**
	 * 토스증권 API를 호출해 미국 시장 캘린더를 조회합니다.
	 *
	 * @param accessToken 토스증권 액세스 토큰
	 * @param baseDate 기준 일자(미국 현지 날짜), {@code null}이면 증권사가 현재 일자를 사용합니다
	 * @return 토스증권 미국 시장 캘린더 응답
	 * @throws NullPointerException 응답 본문이 없는 경우
	 * @throws kr.ai.tomas.trading.domain.exception.TradingException 토스증권 API 호출이 실패한 경우
	 */
	@RetryableOperation(retryableExceptions = RestClientException.class)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.REQUIRED)
	public TossUsMarketCalendarResponse findUsMarketCalendar(
		final String accessToken,
		final LocalDate baseDate
	) {
		return apiExecutor.execute(() -> restTemplate.exchange(
			marketCalendarUri(Market.US, baseDate),
			HttpMethod.GET,
			requestFactory.authorized(accessToken),
			TossUsMarketCalendarResponse.class
		));
	}

	/**
	 * 시장별 캘린더 조회 URI를 구성합니다.
	 *
	 * @param market 조회할 시장
	 * @param baseDate 기준 일자, {@code null}이면 질의 문자열에서 제외합니다
	 * @return 구성된 조회 URI
	 */
	private String marketCalendarUri(
		final Market market,
		final LocalDate baseDate
	) {
		return UriComponentsBuilder
			.fromUriString(properties.getBaseUrl() + properties.getFindMarketCalendarPath())
			.queryParamIfPresent(BASE_DATE_PARAMETER, Optional.ofNullable(baseDate))
			.buildAndExpand(market.code())
			.toUriString();
	}
}
