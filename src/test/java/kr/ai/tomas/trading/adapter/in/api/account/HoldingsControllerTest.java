package kr.ai.tomas.trading.adapter.in.api.account;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.trading.application.command.FindHoldingAssetsCommand;
import kr.ai.tomas.trading.application.port.in.FindHoldingsUseCase;
import kr.ai.tomas.trading.application.result.HoldingAssetsResult;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Currency;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class HoldingsControllerTest {
	private MockMvc mockMvc;

	@Mock
	private FindHoldingsUseCase findHoldingsUseCase;

	/**
	 * 보유 주식 조회 Controller를 독립적으로 테스트할 수 있도록 MockMvc를 구성합니다.
	 */
	@BeforeEach
	void 테스트_환경을_구성한다() {
		mockMvc = MockMvcBuilders
			.standaloneSetup(new HoldingsController(findHoldingsUseCase))
			.build();
		log.info("보유 주식 조회 Controller 테스트 환경을 구성했습니다.");
	}

	/**
	 * 계좌 순번과 종목 필터를 받아 보유 주식과 합산 평가 정보를 반환하는지 검증합니다.
	 *
	 * @throws Exception MockMvc 요청 처리에 실패한 경우
	 */
	@Test
	@DisplayName("토스증권 계좌의 보유 주식을 반환한다")
	void 토스증권_계좌의_보유_주식을_반환한다() throws Exception {
		/* given */
		FindHoldingAssetsCommand command = new FindHoldingAssetsCommand(Broker.TOSS, 1, "005930");
		HoldingAssetsResult result = 보유_주식_결과를_생성한다();
		when(findHoldingsUseCase.findHoldings(command)).thenReturn(result);
		log.info("보유 주식 조회 API를 테스트합니다. symbol={}, expectedHoldingCount={}",
			command.symbol(), result.items().size());

		/* when & then */
		mockMvc.perform(get("/api/v1/account/holdings")
				.param("broker", "toss")
				.param("accountSequence", "1")
				.param("symbol", "005930"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.broker").value("TOSS"))
			.andExpect(jsonPath("$.totalPurchaseAmount.krw").value(6500000))
			.andExpect(jsonPath("$.marketValue.amount.krw").value(7200000))
			.andExpect(jsonPath("$.profitLoss.rate").value(0.1077))
			.andExpect(jsonPath("$.items.length()").value(1))
			.andExpect(jsonPath("$.items[0].symbol").value("005930"))
			.andExpect(jsonPath("$.items[0].quantity").value(100));
		verify(findHoldingsUseCase).findHoldings(command);
		log.info("보유 주식 API 응답을 검증했습니다. holdingCount={}, marketValueKrw={}",
			result.items().size(), result.marketValue().amount().krw());
	}

	/**
	 * Controller 테스트에 사용할 보유 주식 결과를 생성합니다.
	 *
	 * @return 삼성전자 한 종목을 포함한 보유 주식 결과
	 */
	private HoldingAssetsResult 보유_주식_결과를_생성한다() {
		HoldingAssetsResult.MoneyByCurrency purchase =
			new HoldingAssetsResult.MoneyByCurrency(new BigDecimal("6500000"), BigDecimal.ZERO);
		HoldingAssetsResult.MoneyByCurrency market =
			new HoldingAssetsResult.MoneyByCurrency(new BigDecimal("7200000"), BigDecimal.ZERO);
		HoldingAssetsResult.MoneyByCurrency profit =
			new HoldingAssetsResult.MoneyByCurrency(new BigDecimal("700000"), BigDecimal.ZERO);
		HoldingAssetsResult.MoneyByCurrency daily =
			new HoldingAssetsResult.MoneyByCurrency(new BigDecimal("100000"), BigDecimal.ZERO);

		HoldingAssetsResult.Holding holding = new HoldingAssetsResult.Holding(
			"005930",
			"삼성전자",
			"KR",
			Currency.KRW,
			new BigDecimal("100"),
			new BigDecimal("72000"),
			new BigDecimal("65000"),
			new HoldingAssetsResult.HoldingMarketValue(
				new BigDecimal("6500000"),
				new BigDecimal("7200000"),
				new BigDecimal("7050000")
			),
			new HoldingAssetsResult.HoldingProfitLoss(
				new BigDecimal("700000"),
				new BigDecimal("550000"),
				new BigDecimal("0.1077"),
				new BigDecimal("0.0846")
			),
			new HoldingAssetsResult.HoldingDailyProfitLoss(
				new BigDecimal("100000"),
				new BigDecimal("0.0141")
			),
			new HoldingAssetsResult.HoldingCost(
				new BigDecimal("14400"),
				new BigDecimal("135600")
			)
		);

		return new HoldingAssetsResult(
			Broker.TOSS,
			purchase,
			new HoldingAssetsResult.MarketValue(market, market),
			new HoldingAssetsResult.ProfitLoss(
				profit,
				profit,
				new BigDecimal("0.1077"),
				new BigDecimal("0.0846")
			),
			new HoldingAssetsResult.DailyProfitLoss(daily, new BigDecimal("0.0141")),
			List.of(holding)
		);
	}
}
