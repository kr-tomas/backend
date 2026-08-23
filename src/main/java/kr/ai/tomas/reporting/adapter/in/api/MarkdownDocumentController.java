package kr.ai.tomas.reporting.adapter.in.api;

import static org.springframework.http.HttpStatus.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.reporting.application.port.in.CreateMarkdownDocumentUseCase;
import kr.ai.tomas.reporting.application.result.MarkdownDocumentResult;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reporting/markdown-documents")
@Adapter(type = AdapterType.IN)
public class MarkdownDocumentController {
	private final CreateMarkdownDocumentUseCase createMarkdownDocumentUseCase;

	/**
	 * Markdown 문서를 생성하고 로컬 저장소에 저장합니다.
	 *
	 * @param request Markdown 문서 생성 요청
	 * @return 생성된 Markdown 문서 정보
	 */
	@PostMapping
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<MarkdownDocumentResponse> createMarkdownDocument(
		@Valid @RequestBody final CreateMarkdownDocumentRequest request
	) {
		final MarkdownDocumentResult result =
			createMarkdownDocumentUseCase.createMarkdownDocument(request.toCommand());
		return ResponseEntity.status(CREATED).body(MarkdownDocumentResponse.from(result));
	}
}
