package kr.ai.tomas.reporting.application.port.in;

import kr.ai.tomas.reporting.application.command.SendReportEmailCommand;
import kr.ai.tomas.reporting.application.result.ReportEmailDeliveryResult;

/** 생성된 리포트 PDF를 조회하여 이메일로 발송하는 In Port입니다. */
public interface SendReportEmailUseCase {
	/**
	 * 리포트 PDF를 수신자에게 발송합니다.
	 *
	 * @param command 리포트 이메일 발송 명령
	 * @return 리포트 이메일 발송 결과
	 */
	ReportEmailDeliveryResult sendReportEmail(SendReportEmailCommand command);
}
