package kr.ai.tomas.analysis.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.analysis.application.port.out.ReferenceRatesPort;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult;
import kr.ai.tomas.analysis.domain.DefaultReferenceRate;
import kr.ai.tomas.analysis.domain.EFFRReferenceRate;
import kr.ai.tomas.analysis.domain.SOFRAIReferenceRate;
import kr.ai.tomas.analysis.domain.type.ReferenceRateType;
import kr.ai.tomas.analysis.domain.ReferenceRates;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class FindReferenceRatesServiceTest {
	/**
	 * 외부 포트의 기준금리를 애플리케이션 조회 결과로 변환하는지 검증합니다.
	 */
	@Test
	void 기준금리_조회_결과를_반환한다() {
		/* given */
		final ReferenceRatesPort port = mock(ReferenceRatesPort.class);
		final EFFRReferenceRate effr = EFFRReferenceRate.builder()
			.type(ReferenceRateType.EFFR)
			.effectiveDate(LocalDate.parse("2026-08-06"))
			.percentRate(new BigDecimal("3.63"))
			.percentPercentile1(new BigDecimal("3.60"))
			.percentPercentile25(new BigDecimal("3.62"))
			.percentPercentile75(new BigDecimal("3.63"))
			.percentPercentile99(new BigDecimal("3.65"))
			.volumeInBillion(new BigDecimal("113"))
			.targetRateFrom(new BigDecimal("3.50"))
			.targetRateTo(new BigDecimal("3.75"))
			.build();
		final SOFRAIReferenceRate sofrai = SOFRAIReferenceRate.builder()
			.type(ReferenceRateType.SOFRAI)
			.effectiveDate(LocalDate.parse("2026-08-07"))
			.average30day(new BigDecimal("3.62347"))
			.average90day(new BigDecimal("3.62810"))
			.average180day(new BigDecimal("3.66300"))
			.index(new BigDecimal("1.25388891"))
			.build();
		final DefaultReferenceRate sofr = DefaultReferenceRate.builder()
			.type(ReferenceRateType.SOFR)
			.effectiveDate(LocalDate.parse("2026-08-06"))
			.percentRate(new BigDecimal("3.65"))
			.percentPercentile1(new BigDecimal("3.61"))
			.percentPercentile25(new BigDecimal("3.63"))
			.percentPercentile75(new BigDecimal("3.70"))
			.percentPercentile99(new BigDecimal("3.73"))
			.volumeInBillion(new BigDecimal("3055"))
			.build();
		final ReferenceRates rates = new ReferenceRates(List.of(effr, sofrai, sofr));
		when(port.findReferenceRates()).thenReturn(rates);
		log.info("Testing reference rates service. inputRateCount={}, inputType={}",
			rates.rates().size(), rates.rates().getFirst().getType());

		/* when */
		final ReferenceRatesResult result = new FindReferenceRatesService(port).findReferenceRates();
		final ReferenceRatesResult.EFFRReferenceRateResult effrResult =
			(ReferenceRatesResult.EFFRReferenceRateResult)result.rates().getFirst();
		log.info("Reference rates service result. resultRateCount={}, resultType={}, targetRateTo={}",
			result.rates().size(), effrResult.type(), effrResult.targetRateTo());

		/* then */
		assertThat(result.rates()).hasSize(3);
		assertThat(result.rates().get(0)).isInstanceOf(ReferenceRatesResult.EFFRReferenceRateResult.class);
		assertThat(result.rates().getFirst().type()).isEqualTo(ReferenceRateType.EFFR);
		assertThat(effrResult.targetRateTo()).isEqualByComparingTo("3.75");
		assertThat(result.rates().get(1))
			.isInstanceOf(ReferenceRatesResult.SOFRAIReferenceRateResult.class);
		assertThat(result.rates().get(2))
			.isInstanceOf(ReferenceRatesResult.DefaultReferenceRateResult.class);
		verify(port).findReferenceRates();
	}
}
