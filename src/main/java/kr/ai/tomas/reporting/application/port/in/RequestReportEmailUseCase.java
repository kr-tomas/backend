package kr.ai.tomas.reporting.application.port.in;

import kr.ai.tomas.reporting.application.command.SendReportEmailCommand;
import kr.ai.tomas.reporting.application.result.ReportEmailRequestResult;

/** 리포트 이메일 발송 작업을 비동기로 접수하는 In Port입니다. */
public interface RequestReportEmailUseCase {
	/**
	 * 리포트 이메일 발송 작업을 접수합니다.
	 *
	 * @param command 리포트 이메일 발송 명령
	 * @return 비동기 발송 접수 결과
	 */
	ReportEmailRequestResult requestReportEmail(SendReportEmailCommand command);
}
