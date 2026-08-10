package kr.ai.tomas.analysis.domain;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
public class SOFRAIReferenceRate extends ReferenceRate {
	private final BigDecimal average30day;
	private final BigDecimal average90day;
	private final BigDecimal average180day;
	private final BigDecimal index;
}
