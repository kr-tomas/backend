package kr.ai.tomas.reporting.adapter.in.api;

import static org.springframework.http.HttpStatus.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PathVariable;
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
import kr.ai.tomas.reporting.application.port.in.RequestReportEmailUseCase;
import kr.ai.tomas.reporting.application.result.ReportEmailRequestResult;
import lombok.RequiredArgsConstructor;

/** 리포트 이메일 발송 요청을 UseCase로 전달하는 HTTP In Adapter입니다. */
@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reports")
@Adapter(type = AdapterType.IN)
public class SendReportEmailController {
	private final RequestReportEmailUseCase requestReportEmailUseCase;

	/**
	 * 리포트 PDF 이메일 발송을 비동기로 접수합니다.
	 *
	 * @param reportId 발송할 리포트 식별자
	 * @param request 리포트 이메일 발송 요청
	 * @return 리포트 이메일 발송 접수 결과
	 */
	@PostMapping("/{reportId}/email")
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<SendReportEmailResponse> sendReportEmail(
		@PathVariable final String reportId,
		@Valid @RequestBody final SendReportEmailRequest request
	) {
		final ReportEmailRequestResult result = requestReportEmailUseCase.requestReportEmail(
			request.toCommand(reportId));
		return ResponseEntity.status(ACCEPTED).body(SendReportEmailResponse.from(result));
	}
}
