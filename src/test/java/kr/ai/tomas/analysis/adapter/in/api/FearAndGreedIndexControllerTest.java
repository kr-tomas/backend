package kr.ai.tomas.analysis.adapter.in.api;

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

import kr.ai.tomas.analysis.application.port.in.FindFearAndGreedIndexUseCase;
import kr.ai.tomas.analysis.application.result.FearAndGreedIndexResult;
import kr.ai.tomas.analysis.domain.type.FearAndGreedIndicatorType;
import kr.ai.tomas.analysis.domain.type.MarketSentiment;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class FearAndGreedIndexControllerTest {
	private MockMvc mockMvc;

	@Mock
	private FindFearAndGreedIndexUseCase findFearAndGreedIndexUseCase;

	/**
	 * 공포·탐욕 지수 Controller를 독립적으로 테스트할 수 있도록 MockMvc를 구성합니다.
	 */
	@BeforeEach
	void 테스트_환경을_구성한다() {
		mockMvc = MockMvcBuilders
			.standaloneSetup(new FearAndGreedIndexController(findFearAndGreedIndexUseCase))
			.build();
		log.info("공포·탐욕 지수 Controller 테스트 환경을 구성했습니다.");
	}

	/**
	 * CNN 공포·탐욕 지수와 이전 비교값을 API 응답으로 반환하는지 검증합니다.
	 *
	 * @throws Exception MockMvc 요청 처리에 실패한 경우
	 */
	@Test
	@DisplayName("CNN 공포·탐욕 지수를 반환한다")
	void CNN_공포_탐욕_지수를_반환한다() throws Exception {
		/* given */
		FearAndGreedIndexResult result = new FearAndGreedIndexResult(
			new BigDecimal("63.68"),
			MarketSentiment.GREED,
			new BigDecimal("59.71"),
			new BigDecimal("45.22"),
			new BigDecimal("39.77"),
			new BigDecimal("54.71"),
			List.of(
				세부_지표_결과를_생성한다(FearAndGreedIndicatorType.MARKET_MOMENTUM_SP500),
				세부_지표_결과를_생성한다(FearAndGreedIndicatorType.STOCK_PRICE_STRENGTH),
				세부_지표_결과를_생성한다(FearAndGreedIndicatorType.STOCK_PRICE_BREADTH),
				세부_지표_결과를_생성한다(FearAndGreedIndicatorType.PUT_CALL_OPTIONS),
				세부_지표_결과를_생성한다(FearAndGreedIndicatorType.MARKET_VOLATILITY_VIX),
				세부_지표_결과를_생성한다(FearAndGreedIndicatorType.MARKET_VOLATILITY_VIX_50),
				세부_지표_결과를_생성한다(FearAndGreedIndicatorType.SAFE_HAVEN_DEMAND),
				세부_지표_결과를_생성한다(FearAndGreedIndicatorType.JUNK_BOND_DEMAND)
			)
		);
		when(findFearAndGreedIndexUseCase.findFearAndGreedIndex()).thenReturn(result);
		log.info("공포·탐욕 지수 API를 테스트합니다. score={}, sentiment={}",
			result.score(), result.sentiment());

		/* when & then */
		mockMvc.perform(get("/api/v1/analysis/fear-and-greed-index"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.score").value(63.68))
			.andExpect(jsonPath("$.sentiment").value("GREED"))
			.andExpect(jsonPath("$.previousClose").value(59.71))
			.andExpect(jsonPath("$.previousOneWeek").value(45.22))
			.andExpect(jsonPath("$.previousOneMonth").value(39.77))
			.andExpect(jsonPath("$.previousOneYear").value(54.71))
			.andExpect(jsonPath("$.indicators.length()").value(8))
			.andExpect(jsonPath("$.indicators[0].enName").value("Market Momentum S&P500"))
			.andExpect(jsonPath("$.indicators[0].krName").value("시장 모멘텀 S&P500"))
			.andExpect(jsonPath("$.indicators[0].description").isNotEmpty())
			.andExpect(jsonPath("$.indicators[0].score").value(70.00))
			.andExpect(jsonPath("$.indicators[0].sentiment").value("GREED"))
			.andExpect(jsonPath("$.indicators[1].enName").value("Stock Price Strength"))
			.andExpect(jsonPath("$.indicators[1].krName").value("주식가격강도"))
			.andExpect(jsonPath("$.indicators[2].enName").value("Stock Price Breadth"))
			.andExpect(jsonPath("$.indicators[2].krName").value("주가확산도"))
			.andExpect(jsonPath("$.indicators[3].enName").value("Put Call Options"))
			.andExpect(jsonPath("$.indicators[3].krName").value("풋앤콜옵션"))
			.andExpect(jsonPath("$.indicators[4].enName").value("Market Volatility Vix"))
			.andExpect(jsonPath("$.indicators[4].krName").value("시장 모멘텀"))
			.andExpect(jsonPath("$.indicators[5].enName").value("Market Volatility Vix 50"))
			.andExpect(jsonPath("$.indicators[5].krName").value("시장 모멘텀 50"))
			.andExpect(jsonPath("$.indicators[6].enName").value("Safe Haven Demand"))
			.andExpect(jsonPath("$.indicators[6].krName").value("안전채권수요"))
			.andExpect(jsonPath("$.indicators[7].enName").value("Junk Bond Demand"))
			.andExpect(jsonPath("$.indicators[7].krName").value("정크본드수요"));
		verify(findFearAndGreedIndexUseCase).findFearAndGreedIndex();
	}

	/**
	 * Controller 테스트에서 사용할 공포·탐욕 세부 지표 결과를 생성합니다.
	 *
	 * @param type 세부 지표 타입
	 * @return 세부 지표 조회 결과
	 */
	private FearAndGreedIndexResult.IndicatorResult 세부_지표_결과를_생성한다(
		final FearAndGreedIndicatorType type
	) {
		return new FearAndGreedIndexResult.IndicatorResult(
			type,
			new BigDecimal("70.00"),
			MarketSentiment.GREED
		);
	}
}
