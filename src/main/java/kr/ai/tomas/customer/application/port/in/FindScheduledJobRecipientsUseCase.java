package kr.ai.tomas.customer.application.port.in;

import java.util.List;

import kr.ai.tomas.customer.application.result.ScheduledJobRecipientResult;

/** 정기 작업 발송을 신청한 고객을 조회합니다. */
public interface FindScheduledJobRecipientsUseCase {
	List<ScheduledJobRecipientResult> findMacroeconomicReportRecipients();
}
