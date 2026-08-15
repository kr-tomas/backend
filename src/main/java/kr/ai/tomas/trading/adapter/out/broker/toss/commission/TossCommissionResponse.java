package kr.ai.tomas.trading.adapter.out.broker.toss.commission;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.trading.application.result.CommissionResult;
import kr.ai.tomas.trading.domain.type.Broker;
import kr.ai.tomas.trading.domain.type.Market;

public record TossCommissionResponse(
	@JsonProperty("result")
	List<TossCommission> result
) {
	/**
	 * 토스증권 응답을 애플리케이션 수수료 조회 결과로 변환합니다.
	 *
	 * @return 변환된 수수료 조회 결과
	 */
	public CommissionResult toResult() {
		return new CommissionResult(
			Broker.TOSS,
			result.stream()
				.map(TossCommission::toCommission)
				.toList()
		);
	}

	public record TossCommission(
		@JsonProperty("marketCountry")
		Market marketCountry,
		@JsonProperty("commissionRate")
		BigDecimal commissionRate,
		@JsonProperty("startDate")
		LocalDate startDate,
		@JsonProperty("endDate")
		LocalDate endDate
	) {
		/**
		 * 토스증권 시장별 수수료를 애플리케이션 수수료로 변환합니다.
		 *
		 * @return 변환된 시장별 수수료
		 */
		public CommissionResult.Commission toCommission() {
			return new CommissionResult.Commission(marketCountry, commissionRate, startDate, endDate);
		}
	}
}
