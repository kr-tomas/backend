package kr.ai.tomas.reporting.adapter.in.event;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.customer.application.port.in.FindScheduledJobRecipientsUseCase;
import kr.ai.tomas.customer.application.result.ScheduledJobRecipientResult;
import kr.ai.tomas.reporting.application.port.in.SendReportEmailUseCase;
import kr.ai.tomas.reporting.event.MacroeconomicReportGeneratedEvent;

class SendMacroeconomicReportEmailEventListenerTest {
	@Test
	void 생성된_거시경제_리포트를_모든_수신자에게_발송한다() {
		final SendReportEmailUseCase sendUseCase = mock(SendReportEmailUseCase.class);
		final FindScheduledJobRecipientsUseCase findRecipientsUseCase = mock(FindScheduledJobRecipientsUseCase.class);
		when(findRecipientsUseCase.findMacroeconomicReportRecipients())
			.thenReturn(recipients("first@example.com", "second@example.com"));
		final var listener = new SendMacroeconomicReportEmailEventListener(sendUseCase, findRecipientsUseCase);

		listener.send(event());

		verify(sendUseCase, times(2)).sendReportEmail(any());
	}

	@Test
	void 이메일_발송에_실패하면_예외를_전파한다() {
		final SendReportEmailUseCase sendUseCase = mock(SendReportEmailUseCase.class);
		final FindScheduledJobRecipientsUseCase findRecipientsUseCase = mock(FindScheduledJobRecipientsUseCase.class);
		when(findRecipientsUseCase.findMacroeconomicReportRecipients()).thenReturn(recipients("customer@example.com"));
		final IllegalStateException failure = new IllegalStateException("email failed");
		when(sendUseCase.sendReportEmail(any())).thenThrow(failure);
		final var listener = new SendMacroeconomicReportEmailEventListener(sendUseCase, findRecipientsUseCase);

		assertThatThrownBy(() -> listener.send(event())).isSameAs(failure);
	}

	@Test
	void 발송을_신청한_고객이_없으면_이메일을_발송하지_않는다() {
		final SendReportEmailUseCase sendUseCase = mock(SendReportEmailUseCase.class);
		final FindScheduledJobRecipientsUseCase findRecipientsUseCase = mock(FindScheduledJobRecipientsUseCase.class);
		when(findRecipientsUseCase.findMacroeconomicReportRecipients()).thenReturn(List.of());

		new SendMacroeconomicReportEmailEventListener(sendUseCase, findRecipientsUseCase).send(event());

		verifyNoInteractions(sendUseCase);
	}

	private MacroeconomicReportGeneratedEvent event() {
		return new MacroeconomicReportGeneratedEvent(EventTrace.original(new EventId(
			"2026081508000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00")), "20260815-macroeconomic-report");
	}

	private List<ScheduledJobRecipientResult> recipients(final String... emails) {
		return java.util.Arrays.stream(emails)
			.map(email -> ScheduledJobRecipientResult.builder()
				.customerId(ObjectId.of("CUST-CSTM-20260813000000-aaaaaaaaaaa"))
				.emailAddress(email)
				.build())
			.toList();
	}
}
