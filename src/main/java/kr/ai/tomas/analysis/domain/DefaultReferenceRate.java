package kr.ai.tomas.analysis.domain;

import java.math.BigDecimal;

import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
public class DefaultReferenceRate extends ReferenceRate {
	private final BigDecimal percentRate;
	private final BigDecimal percentPercentile1;
	private final BigDecimal percentPercentile25;
	private final BigDecimal percentPercentile75;
	private final BigDecimal percentPercentile99;
	private final BigDecimal volumeInBillion;
}
