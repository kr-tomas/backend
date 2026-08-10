package kr.ai.tomas.reporting.domain.exception;

import kr.ai.tomas.common.execption.GlobalErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;

@AllArgsConstructor
@Getter
public enum ReportingErrorCode implements GlobalErrorCode {
	MARKDOWN_DOCUMENT_NOT_FOUND("REPT00001", "Markdown 문서를 찾을 수 없습니다."),
	MARKDOWN_DOCUMENT_STORAGE_FAILED("REPT00002", "Markdown 문서를 저장하지 못했습니다."),
	PDF_CONVERSION_FAILED("REPT00003", "Markdown 문서를 PDF로 변환하지 못했습니다."),
	PDF_FONT_RESOURCE_NOT_FOUND("REPT00004", "PDF 폰트 리소스를 읽지 못했습니다."),
	MARKDOWN_FILE_NAME_REQUIRED("REPT00005", "Markdown 파일명은 필수입니다."),
	INVALID_MARKDOWN_FILE_NAME("REPT00006", "Markdown 파일명 형식이 올바르지 않습니다."),
	MARKDOWN_CONTENT_REQUIRED("REPT00007", "Markdown 문서 내용은 필수입니다."),
	MARKDOWN_CONTENT_EMPTY("REPT00008", "Markdown 문서 내용은 비어 있을 수 없습니다."),
	PDF_CONFIGURATION_INVALID("REPT00009", "PDF 저장 경로 설정이 올바르지 않습니다."),
	MARKDOWN_STORAGE_CONFIGURATION_INVALID("REPT00010", "Markdown 저장 경로 설정이 올바르지 않습니다."),
	MACROECONOMIC_REPORT_NOT_COMPLETED("REPT00011", "거시경제 리포트 생성 이벤트가 완료되지 않았습니다.");

	private final String code;
	private final String message;
}
