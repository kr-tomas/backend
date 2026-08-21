package kr.ai.tomas.reporting.adapter.in.api;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import kr.ai.tomas.notification.domain.email.EmailAddress;
import kr.ai.tomas.reporting.application.command.SendReportEmailCommand;

/**
 * 리포트 이메일 발송 HTTP 요청입니다.
 *
 * @param email 수신 이메일 주소
 */
public record SendReportEmailRequest(
	@NotBlank @Email @Size(max = EmailAddress.MAX_LENGTH) String email
) {
	/**
	 * 경로의 리포트 식별자와 요청 이메일을 발송 명령으로 변환합니다.
	 *
	 * @param reportId 발송할 리포트 식별자
	 * @return 리포트 이메일 발송 명령
	 */
	public SendReportEmailCommand toCommand(final String reportId) {
		return new SendReportEmailCommand(reportId, email);
	}
}
