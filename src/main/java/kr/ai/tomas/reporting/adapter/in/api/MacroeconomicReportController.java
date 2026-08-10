package kr.ai.tomas.reporting.adapter.in.api;

import static org.springframework.http.HttpStatus.*;

import org.springframework.context.annotation.Profile;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.reporting.application.port.in.CreateMacroeconomicReportUseCase;
import kr.ai.tomas.reporting.application.result.MacroeconomicReportResult;
import lombok.RequiredArgsConstructor;

@Profile("local")
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/reporting/macroeconomic-reports")
@Adapter(type = AdapterType.IN)
public class MacroeconomicReportController {
	private final CreateMacroeconomicReportUseCase createMacroeconomicReportUseCase;

	/**
	 * Analysis 데이터를 조회하여 거시경제 PDF 리포트를 생성합니다.
	 *
	 * @return 생성된 리포트 파일 정보
	 */
	@PostMapping
	public ResponseEntity<MacroeconomicReportResponse> createMacroeconomicReport() {
		final MacroeconomicReportResult result = createMacroeconomicReportUseCase.createMacroeconomicReport();
		return ResponseEntity.status(CREATED).body(MacroeconomicReportResponse.from(result));
	}
}
