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
import kr.ai.tomas.reporting.application.port.in.ConvertMarkdownToPdfUseCase;
import kr.ai.tomas.reporting.application.result.PdfDocumentResult;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reporting/pdf-documents")
@Adapter(type = AdapterType.IN)
public class PdfDocumentController {
	private final ConvertMarkdownToPdfUseCase convertMarkdownToPdfUseCase;

	/**
	 * 저장된 Markdown 문서를 PDF로 변환합니다.
	 *
	 * @param request PDF 변환 요청
	 * @return 생성된 PDF 문서 정보
	 */
	@PostMapping
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<PdfDocumentResponse> convertMarkdownToPdf(
		@Valid @RequestBody final ConvertMarkdownToPdfRequest request
	) {
		final PdfDocumentResult result =
			convertMarkdownToPdfUseCase.convertMarkdownToPdf(request.toCommand());
		return ResponseEntity.status(CREATED).body(PdfDocumentResponse.from(result));
	}
}
