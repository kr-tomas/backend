package kr.ai.tomas.reporting.adapter.in.event;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import org.springframework.context.event.EventListener;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.exchange.event.ExchangeRateCollectedEvent;
import kr.ai.tomas.reporting.application.port.out.MarkdownDocumentPort;
import kr.ai.tomas.reporting.application.port.out.MarkdownToPdfPort;
import kr.ai.tomas.reporting.application.port.out.PortfolioDataSnapshotPort;
import kr.ai.tomas.reporting.application.strategy.PortfolioReportStrategy;
import kr.ai.tomas.reporting.application.strategy.PortfolioReportStrategyRegistry;
import kr.ai.tomas.reporting.domain.MarkdownDocument;
import kr.ai.tomas.reporting.domain.MarkdownFileName;
import kr.ai.tomas.reporting.domain.SavedMarkdownDocument;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;
import lombok.RequiredArgsConstructor;

/** 증권사에 맞는 전략으로 포트폴리오 Markdown과 PDF를 생성합니다. */
@RequiredArgsConstructor
@Adapter(type = AdapterType.IN)
public class GeneratePortfolioReportEventListener {
	private final MarkdownDocumentPort markdownDocumentPort;
	private final MarkdownToPdfPort markdownToPdfPort;
	private final PortfolioDataSnapshotPort snapshotPort;
	private final PortfolioReportStrategyRegistry strategyRegistry;

	/** 수집된 계좌 데이터를 증권사별 전략으로 렌더링하여 Markdown과 PDF를 생성합니다. */
	@EventListener
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.CURRENT)
	public void generate(final ExchangeRateCollectedEvent exchangeRate) {
		final PortfolioDataCollectedEvent event = snapshotPort.take(exchangeRate.requestId())
			.orElseThrow(() -> new ReportingException(PORTFOLIO_DATA_SNAPSHOT_NOT_FOUND));
		final String markdownFileName = event.reportId() + ".md";
		final PortfolioReportStrategy strategy = strategyRegistry.resolve(event.broker());

		final SavedMarkdownDocument markdown = markdownDocumentPort.save(
			new MarkdownDocument(markdownFileName, strategy.render(event, exchangeRate)));
		markdownToPdfPort.convert(new MarkdownFileName(markdown.fileName()));
	}
}
