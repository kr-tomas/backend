package kr.ai.tomas.trading.adapter.out.analysis;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.analysis.application.port.in.FindFearAndGreedIndexUseCase;
import kr.ai.tomas.analysis.application.port.in.FindReferenceRatesUseCase;
import kr.ai.tomas.analysis.application.result.FearAndGreedIndexResult;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult;
import kr.ai.tomas.analysis.domain.type.MarketSentiment;
import kr.ai.tomas.analysis.domain.type.ReferenceRateType;

class AnalysisMacroeconomicSummaryAdapterTest {
	private final FindFearAndGreedIndexUseCase findFearAndGreedIndexUseCase =
		mock(FindFearAndGreedIndexUseCase.class);
	private final FindReferenceRatesUseCase findReferenceRatesUseCase = mock(FindReferenceRatesUseCase.class);

	private final AnalysisMacroeconomicSummaryAdapter adapter =
		new AnalysisMacroeconomicSummaryAdapter(findFearAndGreedIndexUseCase, findReferenceRatesUseCase);

	@Test
	void 거시경제_지표를_조회하면_지수와_기준금리를_한_줄로_요약한다() {
		/* given */
		when(findFearAndGreedIndexUseCase.findFearAndGreedIndex()).thenReturn(index());
		when(findReferenceRatesUseCase.findReferenceRates()).thenReturn(new ReferenceRatesResult(List.of(
			ReferenceRatesResult.DefaultReferenceRateResult.builder()
				.type(ReferenceRateType.OBFR)
				.percentRate(new BigDecimal("4.33"))
				.effectiveDate(LocalDate.of(2026, 8, 20))
				.build(),
			ReferenceRatesResult.EFFRReferenceRateResult.builder()
				.type(ReferenceRateType.EFFR)
				.percentRate(new BigDecimal("4.25"))
				.effectiveDate(LocalDate.of(2026, 8, 20))
				.build(),
			ReferenceRatesResult.SOFRAIReferenceRateResult.builder()
				.type(ReferenceRateType.SOFRAI)
				.index(new BigDecimal("1.12"))
				.effectiveDate(LocalDate.of(2026, 8, 20))
				.build())));

		/* when */
		final String summary = adapter.summarize();

		/* then */
		assertThat(summary)
			.isEqualTo("공포탐욕지수 50(NEUTRAL), 미국 기준금리 OBFR 4.33%, EFFR 4.25%, SOFRAI 지수 1.12");
	}

	private FearAndGreedIndexResult index() {
		return new FearAndGreedIndexResult(new BigDecimal("50"), MarketSentiment.NEUTRAL,
			null, null, null, null, List.of());
	}
}
