package kr.ai.tomas.analysis.domain;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
public class EFFRReferenceRate extends DefaultReferenceRate {
	private final BigDecimal targetRateFrom;
	private final BigDecimal targetRateTo;
}
