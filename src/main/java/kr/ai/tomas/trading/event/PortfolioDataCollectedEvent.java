package kr.ai.tomas.trading.event;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.TraceableEvent;
import kr.ai.tomas.common.currency.Currency;
import lombok.Builder;

/**
 * 증권 계좌의 잔액, 평가금액 및 보유 종목 수집 결과를 전달하는 이벤트입니다.
 *
 * <ul>
 *   <li>송신 서비스: {@code Trading - CollectPortfolioDataEventListener}</li>
 *   <li>수신 서비스: {@code Reporting - RequestPortfolioExchangeRateEventListener}</li>
 * </ul>
 *
 * @param trace 이벤트 추적 정보
 * @param requestId 포트폴리오 리포트 요청 식별자
 * @param reportId 생성할 포트폴리오 리포트 식별자
 * @param broker 조회한 증권사 정보
 * @param collectedAt 포트폴리오 데이터 수집 완료 시각
 * @param account 조회한 증권 계좌 정보
 * @param buyingPower 통화별 매수 가능 금액
 * @param summary 포트폴리오 합산 성과
 * @param holdings 보유 종목 목록
 */
@Builder
public record PortfolioDataCollectedEvent(
	EventTrace trace,
	String requestId,
	String reportId,
	BrokerSnapshot broker,
	Instant collectedAt,
	AccountSnapshot account,
	MoneySnapshot buyingPower,
	PortfolioSummarySnapshot summary,
	List<HoldingSnapshot> holdings
) implements TraceableEvent {
	public record AccountSnapshot(String accountNumber, int accountSequence) {
	}

	public record MoneySnapshot(BigDecimal krw, BigDecimal usd) {
	}

	@Builder
	public record PortfolioSummarySnapshot(
		MoneySnapshot totalPurchaseAmount,
		MoneySnapshot marketValue,
		MoneySnapshot profitLoss,
		BigDecimal profitRate,
		MoneySnapshot dailyProfitLoss,
		BigDecimal dailyProfitRate
	) {
	}

	@Builder
	public record HoldingSnapshot(
		String symbol,
		String name,
		String marketCountry,
		Currency currency,
		BigDecimal quantity,
		BigDecimal lastPrice,
		BigDecimal averagePurchasePrice,
		BigDecimal marketValue,
		BigDecimal profitLoss,
		BigDecimal profitRate,
		BigDecimal dailyProfitLoss,
		BigDecimal dailyProfitRate
	) {
	}
}
