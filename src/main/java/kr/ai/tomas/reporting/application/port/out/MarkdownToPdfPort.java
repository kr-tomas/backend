package kr.ai.tomas.reporting.application.port.out;

import kr.ai.tomas.reporting.domain.MarkdownFileName;
import kr.ai.tomas.reporting.domain.SavedPdfDocument;

public interface MarkdownToPdfPort {
	/**
	 * 외부 변환기를 통해 Markdown 문서를 PDF로 변환하고 저장합니다.
	 *
	 * @param markdownFileName 변환할 Markdown 파일명
	 * @return 저장된 PDF 문서 정보
	 */
	SavedPdfDocument convert(MarkdownFileName markdownFileName);
}
