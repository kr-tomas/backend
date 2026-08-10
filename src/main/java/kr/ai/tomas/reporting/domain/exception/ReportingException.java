package kr.ai.tomas.reporting.domain.exception;

import kr.ai.tomas.common.execption.GlobalException;
import lombok.Getter;

@Getter
public class ReportingException extends GlobalException {
	/**
	 * Reporting 오류 코드로 예외를 생성합니다.
	 *
	 * @param reportingErrorCode Reporting 오류 코드
	 */
	public ReportingException(final ReportingErrorCode reportingErrorCode) {
		super(reportingErrorCode);
	}

	/**
	 * Reporting 오류 코드와 원인 예외로 예외를 생성합니다.
	 *
	 * @param reportingErrorCode Reporting 오류 코드
	 * @param cause 원인이 된 예외
	 */
	public ReportingException(final ReportingErrorCode reportingErrorCode, final Throwable cause) {
		super(reportingErrorCode);
		initCause(cause);
	}
}
