package kr.ai.tomas.reporting.adapter.in.event;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import org.springframework.context.event.EventListener;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.EventTracePropagation;
import kr.ai.tomas.common.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.exchange.event.ExchangeRateCollectedEvent;
import kr.ai.tomas.reporting.application.port.out.MarkdownDocumentPort;
import kr.ai.tomas.reporting.application.port.out.MarkdownToPdfPort;
import kr.ai.tomas.reporting.application.result.PortfolioReportResult;
import kr.ai.tomas.reporting.application.service.PortfolioReportCompletionRegistry;
import kr.ai.tomas.reporting.application.service.PortfolioDataSnapshotRegistry;
import kr.ai.tomas.reporting.application.strategy.PortfolioReportStrategy;
import kr.ai.tomas.reporting.application.strategy.PortfolioReportStrategyRegistry;
import kr.ai.tomas.reporting.domain.MarkdownDocument;
import kr.ai.tomas.reporting.domain.MarkdownFileName;
import kr.ai.tomas.reporting.domain.SavedMarkdownDocument;
import kr.ai.tomas.reporting.domain.SavedPdfDocument;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** 증권사에 맞는 전략으로 포트폴리오 Markdown과 PDF를 생성합니다. */
@Slf4j
@RequiredArgsConstructor
@Adapter(type = AdapterType.IN)
public class GeneratePortfolioReportEventListener {
	private final MarkdownDocumentPort markdownDocumentPort;
	private final MarkdownToPdfPort markdownToPdfPort;
	private final PortfolioReportCompletionRegistry completionRegistry;
	private final PortfolioDataSnapshotRegistry snapshotRegistry;
	private final PortfolioReportStrategyRegistry strategyRegistry;

	/** 수집된 계좌 데이터를 증권사별 전략으로 렌더링하여 Markdown과 PDF를 생성합니다. */
	@EventListener
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.CURRENT)
	public void generate(final ExchangeRateCollectedEvent exchangeRate) {
		final PortfolioDataCollectedEvent event = snapshotRegistry.take(exchangeRate.requestId())
			.orElseThrow(() -> new ReportingException(PORTFOLIO_DATA_SNAPSHOT_NOT_FOUND));
		final String markdownFileName = event.reportId() + ".md";
		final PortfolioReportStrategy strategy = strategyRegistry.resolve(event.broker());
		log.info("Generating portfolio report. orgEventId={}, trzEventId={}, reportId={}, broker={}, holdingCount={}",
			event.trace().orgEventId(), event.trace().trzEventId(), event.reportId(), event.broker().code(),
			event.holdings().size());

		final SavedMarkdownDocument markdown = markdownDocumentPort.save(
			new MarkdownDocument(markdownFileName, strategy.render(event, exchangeRate)));
		final SavedPdfDocument pdf = markdownToPdfPort.convert(new MarkdownFileName(markdown.fileName()));

		completionRegistry.complete(event.requestId(), PortfolioReportResult.builder()
			.orgEventId(exchangeRate.trace().orgEventId().value())
			.trzEventId(exchangeRate.trace().trzEventId().value())
			.reportId(event.reportId())
			.markdownFileName(markdown.fileName())
			.pdfFileName(pdf.fileName())
			.pdfSizeInBytes(pdf.sizeInBytes())
			.createdAt(event.collectedAt())
			.build());

		log.info("Portfolio report generated. reportId={}, broker={}, markdownFileName={}, pdfFileName={}",
			event.reportId(), event.broker().code(), markdown.fileName(), pdf.fileName());
	}
}
