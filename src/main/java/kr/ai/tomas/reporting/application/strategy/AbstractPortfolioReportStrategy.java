package kr.ai.tomas.reporting.application.strategy;

import static kr.ai.tomas.common.currency.CurrencyAmountFormatter.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.exchange.event.ExchangeRateCollectedEvent;
import kr.ai.tomas.reporting.application.document.TomasReportContent;
import kr.ai.tomas.reporting.markdown.MarkdownBlankLine;
import kr.ai.tomas.reporting.markdown.MarkdownHorizontalRule;
import kr.ai.tomas.reporting.markdown.MarkdownImage;
import kr.ai.tomas.reporting.markdown.MarkdownList;
import kr.ai.tomas.reporting.markdown.MarkdownContent;
import kr.ai.tomas.reporting.markdown.MarkdownTable;
import kr.ai.tomas.reporting.markdown.MarkdownTable.Cell;
import kr.ai.tomas.reporting.markdown.MarkdownTable.Column;
import kr.ai.tomas.reporting.markdown.MarkdownText;
import kr.ai.tomas.reporting.markdown.MarkdownTextColor;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent.HoldingSnapshot;

/** 공통 포트폴리오 문서 구조를 제공하고 증권사별 브랜딩을 하위 전략에 위임합니다. */
public abstract class AbstractPortfolioReportStrategy implements PortfolioReportStrategy {
	private static final DateTimeFormatter GENERATED_AT_FORMAT =
		DateTimeFormatter.ofPattern("yyyy.MM.dd HH:mm z").withZone(ZoneId.of("Asia/Seoul"));
	private static final Map<String, Integer> MARKET_ORDER = Map.of("KR", 0, "US", 1);

	@Override
	public final String render(
		final PortfolioDataCollectedEvent event,
		final ExchangeRateCollectedEvent exchangeRate
	) {
		final var summary = event.summary();
		final MarkdownTable reportInformation = MarkdownTable.of(Column.left("항목"), Column.left("내용"))
			.row(Cell.text("리포트 ID"), Cell.code(event.reportId()))
			.row(Cell.text("생성 시각"), Cell.text(GENERATED_AT_FORMAT.format(event.collectedAt())))
			.row(Cell.text("증권사"), Cell.text(event.broker().code()))
			.row(Cell.text("계좌번호"), Cell.code(event.account().accountNumber()))
			.row(Cell.text("매수 가능 금액"),
				Cell.text(formatWon(event.buyingPower().krw()) + " / " + formatDollar(event.buyingPower().usd())));
		final String exchangeRateInformation = "환율정보 "
			+ format(exchangeRate.baseAmount(), exchangeRate.baseCurrency())
			+ " = " + format(exchangeRate.convertedAmount(), exchangeRate.quoteCurrency())
			+ " · 기준시간 " + GENERATED_AT_FORMAT.format(exchangeRate.quotedAt());
		final MarkdownTable performance = MarkdownTable.of(
				Column.left("구분"), Column.right("원화 자산"), Column.right("해외 자산"), Column.right("수익률"))
			.row(Cell.text("투자 원금"), Cell.text(formatWon(summary.totalPurchaseAmount().krw())),
				Cell.text(formatDollar(summary.totalPurchaseAmount().usd())), Cell.text("-"))
			.row(Cell.text("현재 평가 금액"), Cell.text(formatWon(summary.marketValue().krw())),
				Cell.text(formatDollar(summary.marketValue().usd())), Cell.text("-"))
			.row(Cell.text("누적 손익"), signedCell(formatWonChange(summary.profitLoss().krw())),
				signedCell(formatDollarChange(summary.profitLoss().usd())),
				signedCell(formatPercentage(summary.profitRate())))
			.row(Cell.text("당일 손익"), signedCell(formatWonChange(summary.dailyProfitLoss().krw())),
				signedCell(formatDollarChange(summary.dailyProfitLoss().usd())),
				signedCell(formatPercentage(summary.dailyProfitRate())));
		final MarkdownContent markdown = TomasReportContent.create()
			.heading1("TOMAS " + brokerName() + " 포트폴리오 리포트", true)
			.add(reportInformation)
			.heading(6, exchangeRateInformation)
			.heading(2, "한눈에 보는 계좌 성과")
			.add(performance)
			.heading(2, "계좌 성과 안내")
			.add(MarkdownList.unordered()
				.item("현재 평가 금액은 원화 자산 " + formatWon(summary.marketValue().krw())
					+ ", 해외 자산 " + formatDollar(summary.marketValue().usd()) + "입니다.")
				.item(MarkdownText.create().text("투자 원금 대비 누적 손익은 ")
					.append(signedText(formatWonChange(summary.profitLoss().krw())))
					.text(" / ")
					.append(signedText(formatDollarChange(summary.profitLoss().usd())))
					.text("입니다.")))
			.quote(MarkdownText.create().text("누적 수익률: ")
				.append(boldSignedText(formatPercentage(summary.profitRate()))))
			.add(MarkdownList.unordered().item(MarkdownText.create().text("당일 손익은 ")
				.append(signedText(formatWonChange(summary.dailyProfitLoss().krw())))
				.text(" / ")
				.append(signedText(formatDollarChange(summary.dailyProfitLoss().usd())))
				.text("입니다.")))
			.quote(MarkdownText.create().text("당일 수익률: ")
				.append(boldSignedText(formatPercentage(summary.dailyProfitRate()))))
			.add(MarkdownBlankLine.one())
			.heading(2, "보유 종목");
		appendMarketSections(markdown, event.holdings());
		return markdown.add(MarkdownHorizontalRule.INSTANCE)
			.heading(2, "참고")
			.paragraph(referenceText())
			.toMarkdown();
	}

	protected abstract String brokerName();

	protected abstract MarkdownImage brokerLogo();

	protected abstract String referenceText();

	private void appendMarketSections(final MarkdownContent markdown, final List<HoldingSnapshot> holdings) {
		final Map<String, List<HoldingSnapshot>> holdingsByMarket = holdings.stream()
			.collect(Collectors.groupingBy(HoldingSnapshot::marketCountry));
		holdingsByMarket.entrySet().stream()
			.sorted(Comparator.comparingInt(entry -> MARKET_ORDER.getOrDefault(entry.getKey(), 2)))
			.forEach(entry -> appendMarketSection(new MarketSection(markdown, entry.getKey(), entry.getValue())));
	}

	private void appendMarketSection(final MarketSection section) {
		final List<HoldingSnapshot> holdings = section.holdings();
		final Currency currency = holdings.getFirst().currency();
		final BigDecimal purchaseAmount = holdings.stream()
			.map(holding -> holding.averagePurchasePrice().multiply(holding.quantity()))
			.reduce(BigDecimal.ZERO, BigDecimal::add);
		final BigDecimal marketValue = sum(holdings, HoldingSnapshot::marketValue);
		final BigDecimal profitLoss = sum(holdings, HoldingSnapshot::profitLoss);
		final BigDecimal dailyProfitLoss = sum(holdings, HoldingSnapshot::dailyProfitLoss);
		final MarkdownTable table = MarkdownTable.of(
			Column.left("종목"), Column.right("보유 수량"), Column.right("평가 금액"),
			Column.right("누적 손익"), Column.right("수익률"), Column.right("당일 수익률"));
		for (HoldingSnapshot holding : holdings) {
			table.row(Cell.text(displayName(holding.name())), Cell.text(formatQuantity(holding.quantity())),
				Cell.text(format(holding.marketValue(), holding.currency())),
				signedCell(formatChange(holding.profitLoss(), holding.currency())),
				signedCell(formatPercentage(holding.profitRate())),
				signedCell(formatPercentage(holding.dailyProfitRate())));
		}
		table.row(Cell.text("합계"), Cell.text("-"), Cell.text(format(marketValue, currency)),
			signedCell(formatChange(profitLoss, currency)),
			signedCell(formatPercentage(calculateRate(profitLoss, purchaseAmount))),
			signedCell(formatPercentage(calculateRate(dailyProfitLoss, marketValue.subtract(dailyProfitLoss)))));
		section.markdown().heading(3, marketName(section.marketCountry())).add(table);
	}

	private String marketName(final String marketCountry) {
		return Map.of("KR", "국내주식", "US", "해외주식").getOrDefault(marketCountry, marketCountry + " 시장");
	}

	private BigDecimal sum(
		final List<HoldingSnapshot> holdings,
		final java.util.function.Function<HoldingSnapshot, BigDecimal> amountExtractor
	) {
		return holdings.stream().map(amountExtractor).reduce(BigDecimal.ZERO, BigDecimal::add);
	}

	private BigDecimal calculateRate(final BigDecimal profitLoss, final BigDecimal baseAmount) {
		if (baseAmount.signum() == 0) {
			return BigDecimal.ZERO;
		}
		return profitLoss.multiply(BigDecimal.valueOf(100)).divide(baseAmount, 4, RoundingMode.HALF_UP);
	}

	private String displayName(final String name) {
		return name.replaceAll("(.{12})", "$1\u200B");
	}

	/** 부호가 있는 임의 문자열에 국내 증권 리포트 색상 규칙을 적용합니다. */
	private Cell signedCell(final String value) {
		return Cell.inline(signedText(value));
	}

	private MarkdownText signedText(final String value) {
		if (value.startsWith("+")) {
			return MarkdownText.create().color(value, MarkdownTextColor.RED);
		}
		if (value.startsWith("-")) {
			return MarkdownText.create().color(value, MarkdownTextColor.BLUE);
		}
		return MarkdownText.plain(value);
	}

	private MarkdownText boldSignedText(final String value) {
		return MarkdownText.create().bold(signedText(value));
	}

	/** 단일 시장 리포트 섹션에 필요한 Markdown 대상과 보유 종목을 묶습니다. */
	private record MarketSection(
		MarkdownContent markdown,
		String marketCountry,
		List<HoldingSnapshot> holdings
	) {
	}
}
