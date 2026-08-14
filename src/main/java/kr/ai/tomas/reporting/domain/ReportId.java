package kr.ai.tomas.reporting.domain;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.util.regex.Pattern;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

/**
 * 파일 경로와 분리된 리포트 식별자입니다.
 *
 * @param value 리포트 식별자 값
 */
public record ReportId(String value) {
	private static final int MAX_LENGTH = 200;
	private static final Pattern PATTERN = Pattern.compile("[\\p{L}\\p{N}._-]+");

	/** 리포트 식별자가 안전한 단일 파일 식별자인지 검증합니다. */
	public ReportId {
		if (value == null || value.isBlank()) {
			throw new ReportingException(REPORT_ID_REQUIRED);
		}
		value = value.strip();
		if (hasInvalidFormat(value)) {
			throw new ReportingException(INVALID_REPORT_ID);
		}
	}

	private static boolean hasInvalidFormat(final String value) {
		return value.length() > MAX_LENGTH
			|| value.equals(".")
			|| value.equals("..")
			|| !PATTERN.matcher(value).matches();
	}

	/** 리포트 식별자를 PDF 파일명으로 변환합니다. */
	public String toPdfFileName() {
		return value + ".pdf";
	}
}
