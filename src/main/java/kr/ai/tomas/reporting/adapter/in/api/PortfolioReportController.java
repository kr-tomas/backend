package kr.ai.tomas.reporting.adapter.in.api;

import static org.springframework.http.HttpStatus.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.reporting.application.port.in.CreatePortfolioReportUseCase;
import kr.ai.tomas.reporting.application.result.PortfolioReportRequestResult;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reporting/portfolio-reports")
@Adapter(type = AdapterType.IN)
public class PortfolioReportController {
	private final CreatePortfolioReportUseCase createPortfolioReportUseCase;

	/** 요청한 증권사 계좌 상태를 조회하여 Markdown과 PDF 리포트를 생성합니다. */
	@PostMapping
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<PortfolioReportResponse> createPortfolioReport(
		@RequestParam(defaultValue = "TOSS") final String broker,
		@RequestParam final int accountSequence
	) {
		final PortfolioReportRequestResult result =
			createPortfolioReportUseCase.createPortfolioReport(broker, accountSequence);
		return ResponseEntity.status(ACCEPTED).body(PortfolioReportResponse.from(result));
	}
}
