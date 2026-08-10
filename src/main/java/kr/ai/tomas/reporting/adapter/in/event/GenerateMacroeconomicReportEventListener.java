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
		final StringBuilder markdown = new StringBuilder()
			.append("# TOMAS 거시경제 리포트\n\n")
			.append("- 생성 시각: ").append(GENERATED_AT_FORMAT.format(event.collectedAt())).append("\n")
			.append("- ORG 이벤트 ID: `").append(event.trace().orgEventId()).append("`\n")
			.append("- TRZ 이벤트 ID: `").append(event.trace().trzEventId()).append("`\n")
			.append("- 리포트 ID: `").append(event.reportId()).append("`\n\n");
		appendFearAndGreed(markdown, event.fearAndGreed());
		appendReferenceRates(markdown, event);
		return markdown.append("## 참고\n\n")
			.append("본 문서는 New York Fed 기준금리와 CNN Fear & Greed 데이터를 기반으로 자동 생성되었습니다. ")
			.append("투자 판단을 위한 단독 근거로 사용하지 마세요.\n")
			.toString();
	}

	/** 시장 심리 섹션을 추가합니다. */
	private void appendFearAndGreed(final StringBuilder markdown, final FearAndGreedSnapshot index) {
		markdown.append("## 시장 심리\n\n")
			.append("| 구분 | 값 |\n|---|---:|\n")
			.append("| 현재 점수 | ").append(value(index.score())).append(" |\n")
			.append("| 현재 심리 | ").append(index.sentiment()).append(" |\n")
			.append("| 전일 | ").append(value(index.previousClose())).append(" |\n")
			.append("| 1주 전 | ").append(value(index.previousOneWeek())).append(" |\n")
			.append("| 1개월 전 | ").append(value(index.previousOneMonth())).append(" |\n")
			.append("| 1년 전 | ").append(value(index.previousOneYear())).append(" |\n\n");
	}

	/** 미국 기준금리 섹션을 추가합니다. */
	private void appendReferenceRates(final StringBuilder markdown, final MacroeconomicDataCollectedEvent event) {
		markdown.append("## 미국 기준금리\n\n")
			.append("| 타입 | 적용일 | 지표 | 값 |\n|---|---|---|---:|\n");
		for (ReferenceRateSnapshot rate : event.referenceRates()) {
			for (Map.Entry<String, BigDecimal> metric : rate.metrics().entrySet()) {
				markdown.append("| ")
					.append(rate.type())
					.append(" | ")
					.append(rate.effectiveDate())
					.append(" | ")
					.append(metric.getKey())
					.append(" | ")
					.append(value(metric.getValue()))
					.append(" |\n");
			}
		}
		markdown.append('\n');
	}

	/** 숫자를 불필요한 후행 0 없이 문서용 문자열로 변환합니다. */
	private String value(final BigDecimal number) {
		return number.stripTrailingZeros().toPlainString();
	}
}
