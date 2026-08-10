package kr.ai.tomas.analysis.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.analysis.application.port.out.FearAndGreedIndexPort;
import kr.ai.tomas.analysis.application.result.FearAndGreedIndexResult;
import kr.ai.tomas.analysis.domain.FearAndGreedIndex;
import kr.ai.tomas.analysis.domain.type.FearAndGreedIndicatorType;
import kr.ai.tomas.analysis.domain.type.MarketSentiment;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class FindFearAndGreedIndexServiceTest {
	@Mock
	private FearAndGreedIndexPort fearAndGreedIndexPort;
	@InjectMocks
	private FindFearAndGreedIndexService findFearAndGreedIndexService;

	/**
	 * 외부 포트의 공포·탐욕 지수를 애플리케이션 결과로 반환하는지 검증합니다.
	 */
	@Test
	@DisplayName("공포·탐욕 지수 조회 결과를 반환한다")
	void 공포_탐욕_지수_조회_결과를_반환한다() {
		/* given */
		FearAndGreedIndex index = 지수_도메인_객체를_생성한다();
		when(fearAndGreedIndexPort.findFearAndGreedIndex()).thenReturn(index);
		log.info("공포·탐욕 지수 조회 서비스를 테스트합니다. score={}, sentiment={}",
			index.score(), index.sentiment());

		/* when */
		FearAndGreedIndexResult actual = findFearAndGreedIndexService.findFearAndGreedIndex();

		/* then */
		assertThat(actual.score()).isEqualByComparingTo(index.score());
		assertThat(actual.sentiment()).isEqualTo(index.sentiment());
		assertThat(actual.previousClose()).isEqualByComparingTo(index.previousClose());
		assertThat(actual.previousOneWeek()).isEqualByComparingTo(index.previousOneWeek());
		assertThat(actual.previousOneMonth()).isEqualByComparingTo(index.previousOneMonth());
		assertThat(actual.previousOneYear()).isEqualByComparingTo(index.previousOneYear());
		assertThat(actual.indicators()).hasSize(8);
		assertThat(actual.indicators().get(0).score())
			.isEqualByComparingTo(index.marketMomentumSP500().score());
		assertThat(actual.indicators().get(1).sentiment())
			.isEqualTo(index.stockPriceStrength().sentiment());
		assertThat(actual.indicators().get(2).score()).isEqualByComparingTo(index.stockPriceBreadth().score());
		assertThat(actual.indicators().get(3).score()).isEqualByComparingTo(index.putCallOptions().score());
		assertThat(actual.indicators().get(4).score()).isEqualByComparingTo(index.marketVolatilityVix().score());
		assertThat(actual.indicators().get(5).score())
			.isEqualByComparingTo(index.marketVolatilityVix50().score());
		assertThat(actual.indicators().get(6).score()).isEqualByComparingTo(index.safeHavenDemand().score());
		assertThat(actual.indicators().get(7).score()).isEqualByComparingTo(index.junkBondDemand().score());
		verify(fearAndGreedIndexPort).findFearAndGreedIndex();
		log.info("공포·탐욕 지수 조회 결과입니다. score={}, sentiment={}",
			actual.score(), actual.sentiment());
	}

	/**
	 * 서비스 테스트에서 사용할 공포·탐욕 지수 도메인 객체를 생성합니다.
	 *
	 * @return 공포·탐욕 지수 도메인 객체
	 */
	private FearAndGreedIndex 지수_도메인_객체를_생성한다() {
		FearAndGreedIndex.Indicator indicator = new FearAndGreedIndex.Indicator(
			FearAndGreedIndicatorType.MARKET_MOMENTUM_SP500,
			FearAndGreedIndicatorType.MARKET_MOMENTUM_SP500.getDescription(),
			new BigDecimal("63.68"),
			MarketSentiment.GREED
		);
		return new FearAndGreedIndex(
			new BigDecimal("63.68"),
			MarketSentiment.GREED,
			OffsetDateTime.parse("2026-08-07T23:59:47Z"),
			new BigDecimal("59.71"),
			new BigDecimal("45.22"),
			new BigDecimal("39.77"),
			new BigDecimal("54.71"),
			indicator,
			indicator,
			indicator,
			indicator,
			indicator,
			indicator,
			indicator,
			indicator
		);
	}
}
