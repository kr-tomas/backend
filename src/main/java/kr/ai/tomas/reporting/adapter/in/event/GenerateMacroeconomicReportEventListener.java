package kr.ai.tomas.reporting.adapter.in.event;

import java.math.BigDecimal;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.Map;

import org.springframework.context.event.EventListener;

import kr.ai.tomas.analysis.event.MacroeconomicDataCollectedEvent;
import kr.ai.tomas.analysis.event.MacroeconomicDataCollectedEvent.FearAndGreedSnapshot;
import kr.ai.tomas.analysis.event.MacroeconomicDataCollectedEvent.ReferenceRateSnapshot;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.EventTracePropagation;
import kr.ai.tomas.common.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.reporting.application.port.out.MarkdownDocumentPort;
import kr.ai.tomas.reporting.application.port.out.MarkdownToPdfPort;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportResult;
import kr.ai.tomas.reporting.application.service.MacroeconomicReportCompletionRegistry;
import kr.ai.tomas.reporting.domain.MarkdownDocument;
import kr.ai.tomas.reporting.domain.MarkdownFileName;
import kr.ai.tomas.reporting.domain.SavedMarkdownDocument;
import kr.ai.tomas.reporting.domain.SavedPdfDocument;
import kr.ai.tomas.reporting.markdown.MarkdownContent;
import kr.ai.tomas.reporting.markdown.MarkdownHorizontalRule;
import kr.ai.tomas.reporting.markdown.MarkdownTable;
import kr.ai.tomas.reporting.markdown.MarkdownTable.Cell;
import kr.ai.tomas.reporting.markdown.MarkdownTable.Column;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Adapter(type = AdapterType.IN)
public class GenerateMacroeconomicReportEventListener {
	private static final DateTimeFormatter GENERATED_AT_FORMAT =
		DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss z").withZone(ZoneId.of("Asia/Seoul"));

	private final MarkdownDocumentPort markdownDocumentPort;
	private final MarkdownToPdfPort markdownToPdfPort;
	private final MacroeconomicReportCompletionRegistry completionRegistry;

	/**
	 * 수집된 거시경제 데이터로 Markdown과 PDF 리포트를 생성합니다.
	 *
	 * @param event 수집된 거시경제 데이터 이벤트
	 */
	@EventListener
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.CURRENT)
	public void generate(final MacroeconomicDataCollectedEvent event) {
		final String baseName = event.reportId();
		final String markdownFileName = baseName + ".md";
		log.info(
			"Generating macroeconomic report documents. orgEventId={}, trzEventId={}, reportId={}, referenceRateCount={}",
			event.trace().orgEventId(), event.trace().trzEventId(), event.reportId(), event.referenceRates().size());
		final SavedMarkdownDocument markdown = markdownDocumentPort.save(
			new MarkdownDocument(markdownFileName, renderMarkdown(event)));
		final SavedPdfDocument pdf = markdownToPdfPort.convert(new MarkdownFileName(markdown.fileName()));
		completionRegistry.complete(MacroeconomicReportResult.builder()
			.orgEventId(event.trace().orgEventId().value())
			.trzEventId(event.trace().trzEventId().value())
			.reportId(event.reportId())
			.markdownFileName(markdown.fileName())
			.pdfFileName(pdf.fileName())
			.pdfSizeInBytes(pdf.sizeInBytes())
			.createdAt(event.collectedAt())
			.build());
		log.info(
			"Macroeconomic report documents generated. orgEventId={}, trzEventId={}, reportId={}, markdownFileName={}, pdfFileName={}"
			, event.trace().orgEventId()
			, event.trace().trzEventId()
			, event.reportId()
			, markdown.fileName()
			, pdf.fileName());
	}

	/** 수집된 거시경제 데이터를 Markdown 문서로 렌더링합니다. */
	private String renderMarkdown(final MacroeconomicDataCollectedEvent event) {
		final MarkdownTable reportInformation = MarkdownTable.of(Column.left("항목"), Column.left("내용"))
			.row(Cell.text("생성 시각"), Cell.text(GENERATED_AT_FORMAT.format(event.collectedAt())))
			.row(Cell.text("ORG 이벤트 ID"), Cell.code(event.trace().orgEventId()))
			.row(Cell.text("TRZ 이벤트 ID"), Cell.code(event.trace().trzEventId()))
			.row(Cell.text("리포트 ID"), Cell.code(event.reportId()));
		final MarkdownContent markdown = MarkdownContent.create()
			.heading(1, "TOMAS 거시경제 리포트")
			.add(reportInformation);
		appendFearAndGreed(markdown, event.fearAndGreed());
		appendReferenceRates(markdown, event);
		return markdown.add(MarkdownHorizontalRule.INSTANCE)
			.heading(2, "참고")
			.paragraph("본 문서는 New York Fed 기준금리와 CNN Fear & Greed 데이터를 기반으로 자동 생성되었습니다. "
				+ "투자 판단을 위한 단독 근거로 사용하지 마세요.")
			.toMarkdown();
	}

	/** 시장 심리 섹션을 추가합니다. */
	private void appendFearAndGreed(final MarkdownContent markdown, final FearAndGreedSnapshot index) {
		final MarkdownTable table = MarkdownTable.of(Column.left("구분"), Column.right("값"))
			.row(Cell.text("현재 점수"), Cell.text(value(index.score())))
			.row(Cell.text("현재 심리"), Cell.text(index.sentiment()))
			.row(Cell.text("전일"), Cell.text(value(index.previousClose())))
			.row(Cell.text("1주 전"), Cell.text(value(index.previousOneWeek())))
			.row(Cell.text("1개월 전"), Cell.text(value(index.previousOneMonth())))
			.row(Cell.text("1년 전"), Cell.text(value(index.previousOneYear())));
		markdown.heading(2, "시장 심리").add(table);
	}

	/** 미국 기준금리 섹션을 추가합니다. */
	private void appendReferenceRates(final MarkdownContent markdown, final MacroeconomicDataCollectedEvent event) {
		final MarkdownTable table = MarkdownTable.of(
			Column.left("타입"), Column.left("적용일"), Column.left("지표"), Column.right("값"));
		for (ReferenceRateSnapshot rate : event.referenceRates()) {
			for (Map.Entry<String, BigDecimal> metric : rate.metrics().entrySet()) {
				table.row(Cell.text(rate.type()), Cell.text(rate.effectiveDate()),
					Cell.text(metric.getKey()), Cell.text(value(metric.getValue())));
			}
		}
		markdown.heading(2, "미국 기준금리").add(table);
	}

	/** 숫자를 불필요한 후행 0 없이 문서용 문자열로 변환합니다. */
	private String value(final BigDecimal number) {
		return number.stripTrailingZeros().toPlainString();
	}
}
