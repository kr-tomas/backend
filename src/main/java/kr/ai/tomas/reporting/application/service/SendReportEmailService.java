package kr.ai.tomas.reporting.application.service;

import java.util.List;

import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.notification.application.command.SendEmailCommand;
import kr.ai.tomas.notification.application.port.in.SendEmailUseCase;
import kr.ai.tomas.notification.domain.email.EmailAddress;
import kr.ai.tomas.notification.domain.email.EmailAttachment;
import kr.ai.tomas.notification.domain.email.EmailDeliveryResult;
import kr.ai.tomas.notification.domain.email.EmailMessage;
import kr.ai.tomas.reporting.application.command.FindReportPdfCommand;
import kr.ai.tomas.reporting.application.command.SendReportEmailCommand;
import kr.ai.tomas.reporting.application.port.in.FindReportPdfUseCase;
import kr.ai.tomas.reporting.application.port.in.SendReportEmailUseCase;
import kr.ai.tomas.reporting.application.result.ReportEmailDeliveryResult;
import kr.ai.tomas.reporting.application.result.ReportPdfResult;
import kr.ai.tomas.reporting.domain.ReportId;
import lombok.RequiredArgsConstructor;

/** 리포트 PDF를 조회하여 이메일 헥사고날로 발송하는 Application Service입니다. */
@UseCase
@RequiredArgsConstructor
public class SendReportEmailService implements SendReportEmailUseCase {
	private static final String SUBJECT_PREFIX = "[TOMAS] 리포트 ";
	private static final String EMAIL_BODY = "요청하신 TOMAS 리포트 PDF를 첨부합니다.";

	private final FindReportPdfUseCase findReportPdfUseCase;
	private final SendEmailUseCase sendEmailUseCase;

	/**
	 * 리포트 PDF를 조회하고 이메일 첨부파일로 변환하여 발송합니다.
	 *
	 * @param command 리포트 이메일 발송 명령
	 * @return 리포트 이메일 발송 완료 결과
	 */
	@Override
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.REQUIRED)
	public ReportEmailDeliveryResult sendReportEmail(final SendReportEmailCommand command) {
		final ReportId reportId = command.toReportId();
		final EmailAddress recipient = command.toRecipient();
		final ReportPdfResult reportPdf = findReportPdfUseCase.findReportPdf(
			new FindReportPdfCommand(reportId.value()));
		final EmailMessage message = EmailMessage.builder()
			.recipients(List.of(recipient))
			.subject(SUBJECT_PREFIX + reportId.value())
			.body(EMAIL_BODY)
			.attachments(List.of(toAttachment(reportPdf)))
			.build();
		final EmailDeliveryResult delivery = sendEmailUseCase.send(new SendEmailCommand(message));
		return ReportEmailDeliveryResult.from(reportId, delivery);
	}

	/** 조회한 리포트 PDF를 이메일 첨부파일로 변환합니다. */
	private EmailAttachment toAttachment(final ReportPdfResult reportPdf) {
		return new EmailAttachment(
			reportPdf.fileName(), reportPdf.contentType(), reportPdf.content());
	}
}
