package kr.ai.tomas.analysis.adapter.out.referencerates.usa;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;

import kr.ai.tomas.analysis.domain.type.ReferenceRateType;

@JsonIgnoreProperties(ignoreUnknown = true)
public record NewYorkFedReferenceRatesResponse(List<ReferenceRate> refRates) {
	@JsonIgnoreProperties(ignoreUnknown = true)
	public record ReferenceRate(
		LocalDate effectiveDate,
		ReferenceRateType type,
		BigDecimal percentRate,
		BigDecimal percentPercentile1,
		BigDecimal percentPercentile25,
		BigDecimal percentPercentile75,
		BigDecimal percentPercentile99,
		BigDecimal targetRateFrom,
		BigDecimal targetRateTo,
		BigDecimal volumeInBillions,
		BigDecimal average30day,
		BigDecimal average90day,
		BigDecimal average180day,
		BigDecimal index,
		String revisionIndicator
	) {
	}
}
