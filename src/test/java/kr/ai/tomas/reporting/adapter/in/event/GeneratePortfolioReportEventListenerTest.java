package kr.ai.tomas.reporting.adapter.in.event;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.exchange.event.ExchangeRateCollectedEvent;
import kr.ai.tomas.reporting.application.port.out.MarkdownDocumentPort;
import kr.ai.tomas.reporting.application.port.out.MarkdownToPdfPort;
import kr.ai.tomas.reporting.application.port.out.PortfolioDataSnapshotPort;
import kr.ai.tomas.reporting.application.strategy.PortfolioReportStrategyRegistry;
import kr.ai.tomas.reporting.application.strategy.TossPortfolioReportStrategy;
import kr.ai.tomas.reporting.domain.MarkdownDocument;
import kr.ai.tomas.reporting.domain.SavedMarkdownDocument;
import kr.ai.tomas.reporting.domain.SavedPdfDocument;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import kr.ai.tomas.trading.event.BrokerSnapshot;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent.AccountSnapshot;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent.HoldingSnapshot;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent.MoneySnapshot;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent.PortfolioSummarySnapshot;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class GeneratePortfolioReportEventListenerTest {
	private static PortfolioDataCollectedEvent event(final EventTrace trace) {
		final MoneySnapshot purchase = new MoneySnapshot(bd("100000000"), bd("10000"));
		final HoldingSnapshot koreanHolding = HoldingSnapshot.builder()
			.symbol("005930").name("KODEX 미국S&P500TR").marketCountry("KR").currency(Currency.KRW)
			.quantity(bd("1000")).lastPrice(bd("110000")).averagePurchasePrice(bd("100000"))
			.marketValue(bd("110000000")).profitLoss(bd("10000000")).profitRate(bd("10"))
			.dailyProfitLoss(bd("1000000")).dailyProfitRate(bd("1")).build();
		final HoldingSnapshot americanHolding = HoldingSnapshot.builder()
			.symbol("AAPL").name("Apple").marketCountry("US").currency(Currency.USD)
			.quantity(bd("10")).lastPrice(bd("200")).averagePurchasePrice(bd("180"))
			.marketValue(bd("2000")).profitLoss(bd("200")).profitRate(bd("11.1"))
			.dailyProfitLoss(bd("20")).dailyProfitRate(bd("1")).build();
		final HoldingSnapshot negativeHolding = HoldingSnapshot.builder()
			.symbol("LOSS").name("손실 종목").marketCountry("CA").currency(Currency.USD)
			.quantity(BigDecimal.ONE).lastPrice(bd("90")).averagePurchasePrice(bd("100"))
			.marketValue(bd("90")).profitLoss(bd("-10")).profitRate(bd("-10"))
			.dailyProfitLoss(bd("-5")).dailyProfitRate(bd("-5")).build();
		final HoldingSnapshot zeroValueHolding = HoldingSnapshot.builder()
			.symbol("ZERO").name("평가금액 없는 종목").marketCountry("JP").currency(Currency.USD)
			.quantity(BigDecimal.ZERO).lastPrice(BigDecimal.ZERO).averagePurchasePrice(BigDecimal.ZERO)
			.marketValue(BigDecimal.ZERO).profitLoss(BigDecimal.ZERO).profitRate(BigDecimal.ZERO)
			.dailyProfitLoss(BigDecimal.ZERO).dailyProfitRate(BigDecimal.ZERO).build();
		return PortfolioDataCollectedEvent.builder()
			.trace(trace)
			.requestId("portfolio-request")
			.reportId("20260810-120000-TOSS-1234567890")
			.broker(new BrokerSnapshot("TOSS"))
			.collectedAt(Instant.parse("2026-08-10T03:00:00Z"))
			.account(new AccountSnapshot("1234567890", 2))
			.buyingPower(new MoneySnapshot(bd("50000000"), bd("25000.5")))
			.summary(PortfolioSummarySnapshot.builder()
				.totalPurchaseAmount(purchase).marketValue(new MoneySnapshot(bd("110000000"), bd("11000")))
				.profitLoss(new MoneySnapshot(bd("10000000"), bd("1000"))).profitRate(bd("10"))
				.dailyProfitLoss(new MoneySnapshot(bd("1000000"), bd("100"))).dailyProfitRate(bd("1")).build())
			.holdings(List.of(americanHolding, negativeHolding, zeroValueHolding, koreanHolding))
			.build();
	}

	@Test
	void 환율과_연결된_포트폴리오가_없으면_ReportingException이_발생한다() {
		/* given */
		final GeneratePortfolioReportEventListener listener = new GeneratePortfolioReportEventListener(
			mock(MarkdownDocumentPort.class), mock(MarkdownToPdfPort.class),
			mock(PortfolioDataSnapshotPort.class),
			new PortfolioReportStrategyRegistry(Map.of("tossStrategy", new TossPortfolioReportStrategy())));

		/* when & then */
		assertThatThrownBy(() -> listener.generate(exchangeRate(EventTrace.original(
			new EventId("2026081003000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00")))))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00022");
	}

	private static BigDecimal bd(final String value) {
		return new BigDecimal(value);
	}

	/** 계좌 데이터로 토스증권 이미지가 포함된 Markdown과 PDF를 생성하는지 검증합니다. */
	@Test
	void 포트폴리오_이벤트로_토스증권_이미지가_포함된_리포트를_생성한다() {
		/* given */
		final MarkdownDocumentPort markdownPort = mock(MarkdownDocumentPort.class);
		final MarkdownToPdfPort pdfPort = mock(MarkdownToPdfPort.class);
		when(markdownPort.save(any())).thenReturn(new SavedMarkdownDocument("portfolio.md", 1024L));
		when(pdfPort.convert(any())).thenReturn(new SavedPdfDocument("portfolio.pdf", 4096L));
		final EventTrace trace = EventTrace.original(
			new EventId("2026081003000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00")).next();
		final PortfolioDataCollectedEvent event = event(trace);
		final PortfolioDataSnapshotPort snapshotPort = mock(PortfolioDataSnapshotPort.class);
		when(snapshotPort.take("portfolio-request")).thenReturn(java.util.Optional.of(event));
		final var listener = new GeneratePortfolioReportEventListener(markdownPort, pdfPort, snapshotPort,
			new PortfolioReportStrategyRegistry(Map.of("tossStrategy", new TossPortfolioReportStrategy())));
		log.info("Testing portfolio report document generation.");

		/* when */
		final ExchangeRateCollectedEvent exchangeRate = exchangeRate(trace.next());
		listener.generate(exchangeRate);

		/* then */
		final ArgumentCaptor<MarkdownDocument> captor = ArgumentCaptor.forClass(MarkdownDocument.class);
		verify(markdownPort).save(captor.capture());
		assertThat(captor.getValue().content())
			.startsWith("![TOMAS](logo-tomas.png");
		assertThat(captor.getValue().content()).contains(
			"# TOMAS 토스증권 포트폴리오 리포트", "`1234567890`",
			"| 항목 | 내용 |", "| 리포트 ID | `20260810-120000-TOSS-1234567890` |",
			"| 생성 시각 | 2026.08.10 12:00 KST |", "| 증권사 | TOSS |", "| 계좌번호 | `1234567890` |",
			"###### 환율정보 $1 = 1,417 원 · 기준시간 2026.08.10 12:01 KST",
			"> 당일 수익률: **[+1%](tomas-text-color:red)**\n\n&nbsp;\n\n## 보유 종목",
			"| 매수 가능 금액 | 50,000,000 원 / $25,000.5 |",
			"| 투자 원금 | 100,000,000 원 | $10,000 | - |",
			"> 누적 수익률: **[+10%](tomas-text-color:red)**",
			"> 당일 수익률: **[+1%](tomas-text-color:red)**", "### 국내주식", "### 해외주식",
			"누적 손익은 [+10,000,000 원](tomas-text-color:red) "
				+ "/ [+$1,000](tomas-text-color:red)입니다.",
			"당일 손익은 [+1,000,000 원](tomas-text-color:red) "
				+ "/ [+$100](tomas-text-color:red)입니다.",
			"KODEX 미국S&P5\u200B00TR | 1,000주",
			"| 합계 | - | 110,000,000 원 | [+10,000,000 원](tomas-text-color:red) "
				+ "| [+10%](tomas-text-color:red) | [+0.92%](tomas-text-color:red) |",
			"Apple | 10주", "| 합계 | - | $2,000 | [+$200](tomas-text-color:red) "
				+ "| [+11.11%](tomas-text-color:red) | [+1.01%](tomas-text-color:red) |",
			"[-$10](tomas-text-color:blue)", "[-10%](tomas-text-color:blue)",
			"투자 판단");
		assertThat(captor.getValue().content().indexOf("### 국내주식"))
			.isLessThan(captor.getValue().content().indexOf("### 해외주식"));
		assertThat(captor.getValue().content().indexOf("### 해외주식"))
			.isLessThan(captor.getValue().content().indexOf("### JP 시장"));
		assertThat(captor.getValue().content()).doesNotContain("| 구분 | 합계 | 수익률 |");
		assertThat(captor.getValue().content()).doesNotContain("| 적용 환율 |", "| 환율 제공처 |", "| 환율 조회 시각 |");
		assertThat(captor.getValue().content()).doesNotContain("| 심볼 |", "| 시장 |", "| 현재가 |", "005930",
			"- 리포트 ID:", "- 생성 시각:", "- 계좌번호:", "- 매수 가능 금액:");
		verify(pdfPort).convert(argThat(fileName -> fileName.value().equals("portfolio.md")));
		verify(snapshotPort).take(event.requestId());
	}

	private static ExchangeRateCollectedEvent exchangeRate(final EventTrace trace) {
		return ExchangeRateCollectedEvent.builder()
			.trace(trace).requestId("portfolio-request")
			.baseCurrency(Currency.USD).quoteCurrency(Currency.KRW)
			.baseAmount(BigDecimal.ONE).convertedAmount(bd("1417.40")).rate(bd("1417.40"))
			.quotedAt(Instant.parse("2026-08-10T03:01:00Z")).provider("NAVER").build();
	}
}
