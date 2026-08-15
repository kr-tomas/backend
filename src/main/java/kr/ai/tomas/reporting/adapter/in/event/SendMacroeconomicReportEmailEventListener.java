package kr.ai.tomas.reporting.adapter.in.event;

import org.springframework.context.event.EventListener;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.customer.application.port.in.FindScheduledJobRecipientsUseCase;
import kr.ai.tomas.customer.application.result.ScheduledJobRecipientResult;
import kr.ai.tomas.reporting.application.command.SendReportEmailCommand;
import kr.ai.tomas.reporting.application.port.in.SendReportEmailUseCase;
import kr.ai.tomas.reporting.event.MacroeconomicReportGeneratedEvent;
import lombok.RequiredArgsConstructor;

/** 생성된 일일 거시경제 리포트를 발송 신청 고객에게 전송합니다. */
@RequiredArgsConstructor
@Adapter(type = AdapterType.IN)
public class SendMacroeconomicReportEmailEventListener {
	private final SendReportEmailUseCase sendReportEmailUseCase;
	private final FindScheduledJobRecipientsUseCase findRecipientsUseCase;

	/** 생성된 리포트를 수신자별로 발송합니다. */
	@EventListener
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.NEXT)
	public void send(final MacroeconomicReportGeneratedEvent event) {
		for (ScheduledJobRecipientResult recipient : findRecipientsUseCase.findMacroeconomicReportRecipients()) {
			sendReportEmailUseCase.sendReportEmail(SendReportEmailCommand.builder()
				.reportId(event.reportId())
				.recipient(recipient.emailAddress())
				.build());
		}
	}
}
