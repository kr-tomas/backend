package kr.ai.tomas.reporting.application.command;

import kr.ai.tomas.notification.domain.email.EmailAddress;
import kr.ai.tomas.reporting.domain.ReportId;
import lombok.Builder;

/**
 * 생성된 리포트를 이메일로 발송하는 명령입니다.
 *
 * @param reportId 발송할 리포트 식별자
 * @param recipient 수신 이메일 주소
 */
@Builder
public record SendReportEmailCommand(String reportId, String recipient) {
	/** 검증된 리포트 식별자로 변환합니다. */
	public ReportId toReportId() {
		return new ReportId(reportId);
	}

	/** 검증된 수신 이메일 주소로 변환합니다. */
	public EmailAddress toRecipient() {
		return new EmailAddress(recipient);
	}
}
