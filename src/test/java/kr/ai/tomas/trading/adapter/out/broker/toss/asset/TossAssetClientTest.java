package kr.ai.tomas.trading.adapter.out.broker.toss.asset;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.Spy;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpEntity;
import org.springframework.http.HttpMethod;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.client.HttpServerErrorException;
import org.springframework.web.client.RestTemplate;

import kr.ai.tomas.trading.adapter.out.broker.toss.TossRequestFactory;
import kr.ai.tomas.trading.adapter.out.broker.toss.config.TossBrokerProperties;
import kr.ai.tomas.trading.adapter.out.broker.toss.TossApiExecutor;
import kr.ai.tomas.trading.adapter.out.broker.toss.error.TossErrorTranslator;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class TossAssetClientTest {
	private static final String BASE_URL = "https://openapi.tossinvest.com";
	private static final String PATH = "/api/v1/assets";

	@InjectMocks
	private TossAssetClient tossAssetClient;

	@Mock
	private RestTemplate restTemplate;

	@Mock
	private TossBrokerProperties properties;

	@Spy
	private TossRequestFactory requestFactory = new TossRequestFactory();

	@Spy
	private TossApiExecutor apiExecutor = new TossApiExecutor(new TossErrorTranslator());

	/**
	 * 종목 필터와 인증 및 계좌 헤더를 포함해 토스증권 API를 호출하는지 검증합니다.
	 */
	@Test
	@DisplayName("토스증권 보유 주식 API를 호출한다")
	void 토스증권_보유_주식_API를_호출한다() {
		/* given */
		String uri = BASE_URL + PATH + "?symbol=005930";
		TossHoldingAssetsResponse expected = 응답을_생성한다();
		TossHoldingAssetsRequest request = new TossHoldingAssetsRequest("access-token", 1, "005930");
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
		when(properties.getFindAssetPath()).thenReturn(PATH);
		when(restTemplate.exchange(
			eq(uri),
			eq(HttpMethod.GET),
			org.mockito.ArgumentMatchers.<HttpEntity<Void>>any(),
			eq(TossHoldingAssetsResponse.class)
		)).thenReturn(ResponseEntity.ok(expected));
		log.info("토스증권 보유 주식 API 호출을 테스트합니다. uri={}, symbol={}", uri, "005930");

		/* when */
		TossHoldingAssetsResponse actual = tossAssetClient.findHoldingAssets(request);
		log.info("토스증권 보유 주식 API 응답입니다. assetCount={}", actual.assets().items().size());

		/* then */
		assertThat(actual).isEqualTo(expected);
		ArgumentCaptor<HttpEntity<Void>> entityCaptor = ArgumentCaptor.forClass(HttpEntity.class);
		verify(restTemplate).exchange(
			eq(uri),
			eq(HttpMethod.GET),
			entityCaptor.capture(),
			eq(TossHoldingAssetsResponse.class)
		);
		assertThat(entityCaptor.getValue().getHeaders().getFirst("Authorization"))
			.isEqualTo("Bearer access-token");
		assertThat(entityCaptor.getValue().getHeaders().getFirst("X-Tossinvest-Account"))
			.isEqualTo("1");
		log.info("보유 주식 요청 헤더를 검증했습니다. hasAuthorization={}, hasAccountHeader={}",
			entityCaptor.getValue().getHeaders().containsHeader("Authorization"),
			entityCaptor.getValue().getHeaders().containsHeader("X-Tossinvest-Account"));
	}

	/**
	 * 토스증권이 서버 오류를 응답하면 트레이딩 예외로 변환하는지 검증합니다.
	 */
	@Test
	@DisplayName("토스증권 보유 주식 API 오류를 트레이딩 예외로 변환한다")
	void 토스증권이_서버_오류를_응답하면_트레이딩_예외로_변환한다() {
		/* given */
		String uri = BASE_URL + PATH;
		TossHoldingAssetsRequest request = new TossHoldingAssetsRequest("access-token", 1, null);
		when(properties.getBaseUrl()).thenReturn(BASE_URL);
		when(properties.getFindAssetPath()).thenReturn(PATH);
		when(restTemplate.exchange(
			eq(uri),
			eq(HttpMethod.GET),
			org.mockito.ArgumentMatchers.<HttpEntity<Void>>any(),
			eq(TossHoldingAssetsResponse.class)
		)).thenThrow(HttpServerErrorException.create(
			HttpStatus.INTERNAL_SERVER_ERROR, "Internal Server Error", null, null, null));
		log.info("토스증권 보유 주식 API 실패를 테스트합니다. status={}", HttpStatus.INTERNAL_SERVER_ERROR.value());

		/* when */
		/* then */
		assertThatThrownBy(() -> tossAssetClient.findHoldingAssets(request))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.TOSS_API_CALL_FAILED.getCode());
	}

	/**
	 * 테스트에 사용할 빈 보유 주식 응답을 생성합니다.
	 *
	 * @return 합산 금액이 0이고 종목이 없는 응답
	 */
	private TossHoldingAssetsResponse 응답을_생성한다() {
		TossHoldingAssetsResponse.TossMoneyByCurrency money =
			new TossHoldingAssetsResponse.TossMoneyByCurrency(BigDecimal.ZERO, BigDecimal.ZERO);
		return new TossHoldingAssetsResponse(
			new TossHoldingAssetsResponse.TossAssetsOverview(
				money,
				new TossHoldingAssetsResponse.TossMarketValue(money, money),
				new TossHoldingAssetsResponse.TossProfitLoss(
					money,
					money,
					BigDecimal.ZERO,
					BigDecimal.ZERO
				),
				new TossHoldingAssetsResponse.TossDailyProfitLoss(money, BigDecimal.ZERO),
				List.of()
			)
		);
	}
}
