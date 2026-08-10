package kr.ai.tomas.reporting.application.port.in;

import kr.ai.tomas.reporting.application.command.ConvertMarkdownToPdfCommand;
import kr.ai.tomas.reporting.application.result.PdfDocumentResult;

public interface ConvertMarkdownToPdfUseCase {
	/**
	 * 저장된 Markdown 문서를 PDF로 변환합니다.
	 *
	 * @param command PDF 변환 명령
	 * @return PDF 문서 변환 결과
	 */
	PdfDocumentResult convertMarkdownToPdf(ConvertMarkdownToPdfCommand command);
}
