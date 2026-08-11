package kr.ai.tomas.reporting.domain.exception;

import kr.ai.tomas.common.exception.GlobalErrorCode;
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
	FILE_STORAGE_CONFIGURATION_INVALID("REPT00010", "파일 저장 경로 설정이 올바르지 않습니다."),
	PDF_IMAGE_RESOURCE_NOT_FOUND("REPT00013", "PDF 이미지 리소스를 읽지 못했습니다."),
	INVALID_MARKDOWN_IMAGE("REPT00014", "Markdown 이미지 설정이 올바르지 않습니다."),
	INVALID_MARKDOWN_BLANK_LINE("REPT00015", "Markdown 빈 줄 개수는 1개 이상이어야 합니다."),
	INVALID_MARKDOWN_CONTENT_ELEMENT("REPT00016", "Markdown 문서 요소가 올바르지 않습니다."),
	INVALID_MARKDOWN_TABLE("REPT00017", "Markdown 표 구성이 올바르지 않습니다."),
	INVALID_MARKDOWN_INLINE("REPT00018", "Markdown 인라인 문자 구성이 올바르지 않습니다."),
	INVALID_MARKDOWN_LINK("REPT00019", "Markdown URL 링크가 올바르지 않습니다."),
	INVALID_MARKDOWN_LIST("REPT00020", "Markdown 목록 구성이 올바르지 않습니다."),
	UNSUPPORTED_PORTFOLIO_REPORT_BROKER("REPT00021", "지원하지 않는 포트폴리오 리포트 증권사입니다."),
	PORTFOLIO_DATA_SNAPSHOT_NOT_FOUND("REPT00022", "포트폴리오 데이터 스냅샷을 찾을 수 없습니다."),
	REPORT_ID_REQUIRED("REPT00023", "리포트 ID는 필수입니다."),
	INVALID_REPORT_ID("REPT00024", "리포트 ID 형식이 올바르지 않습니다."),
	REPORT_PDF_NOT_FOUND("REPT00025", "리포트 PDF를 찾을 수 없습니다."),
	REPORT_PDF_READ_FAILED("REPT00026", "리포트 PDF를 읽지 못했습니다."),
	REPORT_PDF_SIZE_EXCEEDED("REPT00027", "리포트 PDF는 최대 10MiB까지 발송할 수 있습니다."),
	REPORT_PDF_INVALID("REPT00028", "리포트 PDF 정보가 올바르지 않습니다.");

	private final String code;
	private final String message;
}
