package kr.ai.tomas.reporting.application.service;

import static org.assertj.core.api.Assertions.*;
import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;
import static org.mockito.Mockito.*;

import java.time.Instant;
import java.util.UUID;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.notification.application.command.SendEmailCommand;
import kr.ai.tomas.notification.application.port.in.SendEmailUseCase;
import kr.ai.tomas.notification.domain.email.EmailDeliveryResult;
import kr.ai.tomas.reporting.application.command.FindReportPdfCommand;
import kr.ai.tomas.reporting.application.command.SendReportEmailCommand;
import kr.ai.tomas.reporting.application.port.in.FindReportPdfUseCase;
import kr.ai.tomas.reporting.application.result.ReportPdfResult;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class SendReportEmailServiceTest {
	private final FindReportPdfUseCase findReportPdfUseCase = mock(FindReportPdfUseCase.class);
	private final SendEmailUseCase sendEmailUseCase = mock(SendEmailUseCase.class);
	private final SendReportEmailService service =
		new SendReportEmailService(findReportPdfUseCase, sendEmailUseCase);

	/** PDF를 첨부한 이메일을 이메일 UseCase로 발송하는지 검증합니다. */
	@Test
	void 리포트_PDF를_이메일_UseCase로_발송한다() {
		/* given */
		final String reportIdValue = "20260812-macroeconomic-report";
		when(findReportPdfUseCase.findReportPdf(new FindReportPdfCommand(reportIdValue)))
			.thenReturn(ReportPdfResult.builder()
			.reportId(reportIdValue)
			.fileName(reportIdValue + ".pdf")
			.contentType("application/pdf")
			.content(new byte[] {1, 2, 3})
			.build());
		final UUID deliveryId = UUID.fromString("6ff84eb4-e708-4e74-8447-e20e9ec78780");
		final Instant sentAt = Instant.parse("2026-08-12T03:00:00Z");
		when(sendEmailUseCase.send(any(SendEmailCommand.class)))
			.thenReturn(new EmailDeliveryResult(deliveryId, sentAt));
		log.info("Testing report email delivery. reportId={}, recipient={}",
			reportIdValue, "customer@example.com");

		/* when */
		final var result = service.sendReportEmail(
			new SendReportEmailCommand(reportIdValue, "customer@example.com"));

		/* then */
		assertThat(result.reportId()).isEqualTo(reportIdValue);
		assertThat(result.deliveryId()).isEqualTo(deliveryId);
		assertThat(result.sentAt()).isEqualTo(sentAt);
		verify(sendEmailUseCase).send(argThat(this::validEmailCommand));
	}

	/** 조회한 PDF가 없으면 이메일 UseCase를 호출하지 않는지 검증합니다. */
	@Test
	void 리포트_PDF가_없으면_예외가_발생한다() {
		final String reportIdValue = "missing-report";
		when(findReportPdfUseCase.findReportPdf(new FindReportPdfCommand(reportIdValue)))
			.thenThrow(new ReportingException(REPORT_PDF_NOT_FOUND));

		assertThatThrownBy(() -> service.sendReportEmail(
			new SendReportEmailCommand(reportIdValue, "customer@example.com")))
			.isInstanceOf(ReportingException.class)
			.hasFieldOrPropertyWithValue("code", "REPT00025");
		verifyNoInteractions(sendEmailUseCase);
	}

	@Test
	void 이메일_발송에_실패하면_예외를_전파한다() {
		final String reportIdValue = "20260812-macroeconomic-report";
		when(findReportPdfUseCase.findReportPdf(new FindReportPdfCommand(reportIdValue)))
			.thenReturn(ReportPdfResult.builder()
				.reportId(reportIdValue)
				.fileName(reportIdValue + ".pdf")
				.contentType("application/pdf")
				.content(new byte[] {1})
				.build());
		final IllegalStateException failure = new IllegalStateException("email failed");
		when(sendEmailUseCase.send(any())).thenThrow(failure);

		assertThatThrownBy(() -> service.sendReportEmail(
			new SendReportEmailCommand(reportIdValue, "customer@example.com")))
			.isSameAs(failure);
	}

	/** 이메일 헥사고날에 전달한 명령의 수신자, 본문과 PDF 첨부를 검증합니다. */
	private boolean validEmailCommand(final SendEmailCommand command) {
		assertThat(command.message().recipients()).singleElement()
			.extracting(recipient -> recipient.value())
			.isEqualTo("customer@example.com");
		assertThat(command.message().subject()).isEqualTo(
			"[TOMAS] 리포트 20260812-macroeconomic-report");
		assertThat(command.message().body()).isEqualTo("요청하신 TOMAS 리포트 PDF를 첨부합니다.");
		assertThat(command.message().attachments()).singleElement().satisfies(attachment -> {
			assertThat(attachment.fileName()).isEqualTo("20260812-macroeconomic-report.pdf");
			assertThat(attachment.contentType()).isEqualTo("application/pdf");
			assertThat(attachment.content()).containsExactly(1, 2, 3);
		});
		return true;
	}
}
