package kr.ai.tomas.notification.adapter.in.shell;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.List;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.shell.ShellOutput;
import kr.ai.tomas.notification.application.command.SendEmailCommand;
import kr.ai.tomas.notification.application.port.in.SendEmailUseCase;
import kr.ai.tomas.notification.domain.email.EmailAddress;
import kr.ai.tomas.notification.domain.email.EmailAttachment;
import kr.ai.tomas.notification.domain.email.EmailMessage;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class NotificationShell {
	private final SendEmailUseCase sendEmailUseCase;
	private final ShellOutput shellOutput;

	@Command(name = "email send", description = "이메일을 발송합니다.")
	public String sendEmail(
		@Option(longName = "recipients", required = true, description = "쉼표로 구분한 이메일 주소")
		final String recipients,
		@Option(longName = "subject", required = true) final String subject,
		@Option(longName = "body", required = true) final String body,
		@Option(longName = "attachments", description = "쉼표로 구분한 첨부파일 경로") final String attachments
	) throws IOException {
		final EmailMessage message = EmailMessage.builder()
			.recipients(split(recipients).stream().map(EmailAddress::new).toList())
			.subject(subject)
			.body(body)
			.attachments(toAttachments(attachments))
			.build();
		return shellOutput.print(sendEmailUseCase.send(new SendEmailCommand(message)));
	}

	private List<EmailAttachment> toAttachments(final String attachments) throws IOException {
		if (attachments == null || attachments.isBlank()) {
			return List.of();
		}
		return split(attachments).stream().map(Path::of).map(this::readAttachment).toList();
	}

	private EmailAttachment readAttachment(final Path path) {
		try {
			final String contentType = Files.probeContentType(path);
			return new EmailAttachment(path.getFileName().toString(),
				contentType == null ? "application/octet-stream" : contentType, Files.readAllBytes(path));
		} catch (IOException exception) {
			throw new IllegalArgumentException("첨부파일을 읽을 수 없습니다: " + path, exception);
		}
	}

	private List<String> split(final String values) {
		return Arrays.stream(values.split(",")).map(String::trim).filter(value -> !value.isEmpty()).toList();
	}
}
