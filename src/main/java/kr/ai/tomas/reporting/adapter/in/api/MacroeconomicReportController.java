package kr.ai.tomas.reporting.adapter.in.api;

import static org.springframework.http.HttpStatus.*;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.reporting.application.port.in.CreateMacroeconomicReportUseCase;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportRequestResult;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reporting/macroeconomic-reports")
@Adapter(type = AdapterType.IN)
public class MacroeconomicReportController {
	private final CreateMacroeconomicReportUseCase createMacroeconomicReportUseCase;

	/**
	 * Analysis 데이터를 조회하여 거시경제 PDF 리포트를 생성합니다.
	 *
	 * @return 비동기 리포트 생성 접수 정보
	 */
	@PostMapping
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<MacroeconomicReportResponse> createMacroeconomicReport() {
		final MacroeconomicReportRequestResult result = createMacroeconomicReportUseCase.createMacroeconomicReport();
		return ResponseEntity.status(ACCEPTED).body(MacroeconomicReportResponse.from(result));
	}
}
