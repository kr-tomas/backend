package kr.ai.tomas.reporting.application.port.in;

import kr.ai.tomas.reporting.application.command.CreateMarkdownDocumentCommand;
import kr.ai.tomas.reporting.application.result.MarkdownDocumentResult;

public interface CreateMarkdownDocumentUseCase {
	/**
	 * Markdown 문서를 생성하고 저장합니다.
	 *
	 * @param command Markdown 문서 생성 명령
	 * @return Markdown 문서 저장 결과
	 */
	MarkdownDocumentResult createMarkdownDocument(CreateMarkdownDocumentCommand command);
}
