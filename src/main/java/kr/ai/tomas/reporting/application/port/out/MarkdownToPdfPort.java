package kr.ai.tomas.reporting.application.port.out;

import java.util.Optional;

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

	/**
	 * Markdown 파일명에 대응하는 기존 PDF 문서를 조회합니다.
	 *
	 * @param markdownFileName 원본 Markdown 파일명
	 * @return 기존 PDF가 있으면 파일 정보, 없으면 빈 값
	 */
	Optional<SavedPdfDocument> find(MarkdownFileName markdownFileName);
}
