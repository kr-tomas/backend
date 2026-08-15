package kr.ai.tomas.trading.application.result;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Market;

public record CommissionResult(
	Broker broker,
	List<Commission> commissions
) {
	public record Commission(
		Market market,
		BigDecimal commissionRate,
		LocalDate startDate,
		LocalDate endDate
	) {
	}
}
