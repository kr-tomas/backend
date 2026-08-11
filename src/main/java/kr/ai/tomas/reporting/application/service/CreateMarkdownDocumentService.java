package kr.ai.tomas.reporting.application.service;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.reporting.application.command.CreateMarkdownDocumentCommand;
import kr.ai.tomas.reporting.application.port.in.CreateMarkdownDocumentUseCase;
import kr.ai.tomas.reporting.application.port.out.MarkdownDocumentPort;
import kr.ai.tomas.reporting.application.result.MarkdownDocumentResult;
import kr.ai.tomas.reporting.domain.MarkdownDocument;
import kr.ai.tomas.reporting.domain.SavedMarkdownDocument;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class CreateMarkdownDocumentService implements CreateMarkdownDocumentUseCase {
	private final MarkdownDocumentPort markdownDocumentPort;

	/**
	 * Markdown 문서 생성 명령을 검증하고 외부 저장소에 저장합니다.
	 *
	 * @param command Markdown 문서 생성 명령
	 * @return Markdown 문서 저장 결과
	 */
	@Override
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.REQUIRED)
	public MarkdownDocumentResult createMarkdownDocument(final CreateMarkdownDocumentCommand command) {
		final MarkdownDocument document = command.toDomain();
		final SavedMarkdownDocument savedDocument = markdownDocumentPort.save(document);
		return MarkdownDocumentResult.from(savedDocument);
	}
}
