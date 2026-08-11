package kr.ai.tomas.reporting.application.service;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.reporting.application.command.ConvertMarkdownToPdfCommand;
import kr.ai.tomas.reporting.application.port.in.ConvertMarkdownToPdfUseCase;
import kr.ai.tomas.reporting.application.port.out.MarkdownToPdfPort;
import kr.ai.tomas.reporting.application.result.PdfDocumentResult;
import kr.ai.tomas.reporting.domain.MarkdownFileName;
import kr.ai.tomas.reporting.domain.SavedPdfDocument;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class ConvertMarkdownToPdfService implements ConvertMarkdownToPdfUseCase {
	private final MarkdownToPdfPort markdownToPdfPort;

	/**
	 * Markdown 파일명을 검증하고 외부 변환기를 통해 PDF로 변환합니다.
	 *
	 * @param command PDF 변환 명령
	 * @return PDF 문서 변환 결과
	 */
	@Override
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.REQUIRED)
	public PdfDocumentResult convertMarkdownToPdf(final ConvertMarkdownToPdfCommand command) {
		final MarkdownFileName fileName = command.toMarkdownFileName();
		final SavedPdfDocument savedDocument = markdownToPdfPort.convert(fileName);
		return PdfDocumentResult.from(savedDocument);
	}
}
