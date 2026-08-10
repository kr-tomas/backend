package kr.ai.tomas.analysis.adapter.in.api;

import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import kr.ai.tomas.analysis.application.port.in.FindReferenceRatesUseCase;
import kr.ai.tomas.analysis.application.result.ReferenceRatesResult;
import kr.ai.tomas.analysis.domain.type.ReferenceRateType;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class ReferenceRatesControllerTest {
	/**
	 * 최신 기준금리 조회 요청의 HTTP 상태와 응답 본문 계약을 검증합니다.
	 *
	 * @throws Exception MockMvc 요청 처리에 실패한 경우
	 */
	@Test
	void 최신_기준금리를_API로_반환한다() throws Exception {
		/* given */
		final FindReferenceRatesUseCase useCase = mock(FindReferenceRatesUseCase.class);
		final ReferenceRatesResult result = new ReferenceRatesResult(List.of(
			new ReferenceRatesResult.SOFRAIReferenceRateResult(ReferenceRateType.SOFRAI,
				LocalDate.parse("2026-08-07"), new BigDecimal("3.62347"), new BigDecimal("3.62810"),
				new BigDecimal("3.66300"), new BigDecimal("1.25388891")),
			new ReferenceRatesResult.EFFRReferenceRateResult(ReferenceRateType.EFFR,
				LocalDate.parse("2026-08-06"), new BigDecimal("3.63"), new BigDecimal("3.60"),
				new BigDecimal("3.62"), new BigDecimal("3.63"), new BigDecimal("3.65"),
				new BigDecimal("113"), new BigDecimal("3.50"), new BigDecimal("3.75")),
			new ReferenceRatesResult.DefaultReferenceRateResult(ReferenceRateType.SOFR,
				LocalDate.parse("2026-08-06"), new BigDecimal("3.65"), new BigDecimal("3.61"),
				new BigDecimal("3.63"), new BigDecimal("3.70"), new BigDecimal("3.73"),
				new BigDecimal("3055"))));
		when(useCase.findReferenceRates()).thenReturn(result);
		log.info("Testing reference rates API. expectedRateCount={}, expectedType={}",
			result.rates().size(), result.rates().getFirst().type());

		/* when & then */
		MockMvcBuilders.standaloneSetup(new ReferenceRatesController(useCase)).build()
			.perform(get("/api/v1/analysis/reference-rates"))
			.andExpect(status().isOk())
			.andExpect(jsonPath("$.rates.SOFRAI.effectiveDate").value("2026-08-07"))
			.andExpect(jsonPath("$.rates.SOFRAI.type").doesNotExist())
			.andExpect(jsonPath("$.rates.SOFRAI.average30day").value(3.62347))
			.andExpect(jsonPath("$.rates.SOFRAI.index").value(1.25388891))
			.andExpect(jsonPath("$.rates.SOFRAI.percentRate").doesNotExist())
			.andExpect(jsonPath("$.rates.SOFRAI.volumeInBillions").doesNotExist())
			.andExpect(jsonPath("$.rates.SOFRAI.revisionIndicator").doesNotExist())
			.andExpect(jsonPath("$.rates.EFFR.type").doesNotExist())
			.andExpect(jsonPath("$.rates.EFFR.percentRate").value(3.63))
			.andExpect(jsonPath("$.rates.EFFR.targetRateFrom").value(3.50))
			.andExpect(jsonPath("$.rates.EFFR.volumeInBillions").value(113))
			.andExpect(jsonPath("$.rates.EFFR.average30day").doesNotExist())
			.andExpect(jsonPath("$.rates.EFFR.index").doesNotExist())
			.andExpect(jsonPath("$.rates.EFFR.revisionIndicator").doesNotExist())
			.andExpect(jsonPath("$.rates.SOFR.percentRate").value(3.65))
			.andExpect(jsonPath("$.rates.SOFR.targetRateFrom").doesNotExist());
		verify(useCase).findReferenceRates();
		log.info("Reference rates API response verified. status={}, rateCount={}, type={}",
			200, result.rates().size(), result.rates().getFirst().type());
	}
}
