package kr.ai.tomas.analysis.domain;

import java.time.LocalDate;

import kr.ai.tomas.analysis.domain.type.ReferenceRateType;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.experimental.SuperBuilder;

@Getter
@SuperBuilder
@AllArgsConstructor
public abstract class ReferenceRate {
	private final ReferenceRateType type;
	private final LocalDate effectiveDate;
}
