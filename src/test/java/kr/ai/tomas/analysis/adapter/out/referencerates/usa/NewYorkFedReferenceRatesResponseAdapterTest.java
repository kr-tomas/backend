package kr.ai.tomas.analysis.adapter.out.referencerates.usa;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.analysis.domain.DefaultReferenceRate;
import kr.ai.tomas.analysis.domain.EFFRReferenceRate;
import kr.ai.tomas.analysis.domain.ReferenceRates;
import kr.ai.tomas.analysis.domain.SOFRAIReferenceRate;
import kr.ai.tomas.analysis.domain.type.ReferenceRateType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class NewYorkFedReferenceRatesResponseAdapterTest {
	/**
	 * 뉴욕 연준 응답을 기준금리 도메인 객체로 변환하는지 검증합니다.
	 */
	@Test
	void 뉴욕_연준_응답을_기준금리_도메인으로_변환한다() {
		/* given */
		final NewYorkFedClient client = mock(NewYorkFedClient.class);
		final NewYorkFedReferenceRatesResponse response = new NewYorkFedReferenceRatesResponse(List.of(
			new NewYorkFedReferenceRatesResponse.ReferenceRate(LocalDate.parse("2026-08-07"),
				ReferenceRateType.SOFRAI, null, null, null, null, null, null, null, null,
				new BigDecimal("3.62347"), new BigDecimal("3.62810"),
				new BigDecimal("3.66300"), new BigDecimal("1.25388891"), ""),
			new NewYorkFedReferenceRatesResponse.ReferenceRate(LocalDate.parse("2026-08-06"),
				ReferenceRateType.EFFR, new BigDecimal("3.63"), new BigDecimal("3.60"),
				new BigDecimal("3.62"), new BigDecimal("3.63"), new BigDecimal("3.65"),
				new BigDecimal("3.50"), new BigDecimal("3.75"), new BigDecimal("113"),
				null, null, null, null, ""),
			new NewYorkFedReferenceRatesResponse.ReferenceRate(LocalDate.parse("2026-08-06"),
				ReferenceRateType.SOFR, new BigDecimal("3.65"), new BigDecimal("3.61"),
				new BigDecimal("3.63"), new BigDecimal("3.70"), new BigDecimal("3.73"),
				null, null, new BigDecimal("3055"), null, null, null, null, "")
		));
		when(client.findReferenceRates()).thenReturn(response);
		log.info("Testing New York Fed reference rates adapter. responseRateCount={}", response.refRates().size());

		/* when */
		final ReferenceRates actual = new NewYorkFedReferenceRatesAdapter(client).findReferenceRates();
		log.info("Reference rates adapter result. actualRateCount={}, types={}",
			actual.rates().size(), actual.rates().stream().map(rate -> rate.getType().name()).toList());

		/* then */
		assertThat(actual.rates()).hasSize(3);
		assertThat(actual.rates().get(0)).isInstanceOf(SOFRAIReferenceRate.class);
		assertThat(((SOFRAIReferenceRate)actual.rates().get(0)).getIndex())
			.isEqualByComparingTo("1.25388891");
		assertThat(actual.rates().get(1)).isInstanceOf(EFFRReferenceRate.class);
		assertThat(((EFFRReferenceRate)actual.rates().get(1)).getTargetRateTo())
			.isEqualByComparingTo("3.75");
		assertThat(actual.rates().get(2)).isExactlyInstanceOf(DefaultReferenceRate.class);
		assertThat(((DefaultReferenceRate)actual.rates().get(2)).getVolumeInBillion())
			.isEqualByComparingTo("3055");
		verify(client).findReferenceRates();
	}
}
