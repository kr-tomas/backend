package kr.ai.tomas.reporting.application.port.out;

import java.util.Optional;

import kr.ai.tomas.reporting.domain.ReportId;
import kr.ai.tomas.reporting.domain.ReportPdfDocument;

/** 저장소에서 생성된 리포트 PDF를 조회하는 Out Port입니다. */
public interface ReportPdfPort {
	/**
	 * 리포트 식별자에 대응하는 PDF를 조회합니다.
	 *
	 * @param reportId 조회할 리포트 식별자
	 * @return PDF가 존재하면 문서, 존재하지 않으면 빈 값
	 */
	Optional<ReportPdfDocument> findByReportId(ReportId reportId);
}
