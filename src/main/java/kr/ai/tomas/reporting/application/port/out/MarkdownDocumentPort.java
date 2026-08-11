package kr.ai.tomas.reporting.application.port.out;

import kr.ai.tomas.reporting.domain.MarkdownDocument;
import kr.ai.tomas.reporting.domain.SavedMarkdownDocument;

public interface MarkdownDocumentPort {
	/**
	 * Markdown 문서를 외부 저장소에 저장합니다.
	 *
	 * @param document 저장할 Markdown 문서
	 * @return 저장된 Markdown 문서 정보
	 */
	SavedMarkdownDocument save(MarkdownDocument document);
}
