package kr.ai.tomas.email.domain;

import static org.assertj.core.api.Assertions.*;

import java.util.List;
import java.util.stream.IntStream;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.email.domain.exception.EmailException;

class EmailMessageTest {
	@Test
	void 첨부파일이_없으면_빈_목록으로_생성한다() {
		final EmailMessage message = EmailMessage.builder()
			.recipients(List.of(new EmailAddress("user@example.com")))
			.subject("리포트")
			.body("리포트를 전달합니다.")
			.build();

		assertThat(message.attachments()).isEmpty();
		assertThat(message.recipients()).hasSize(1);
	}

	@Test
	void 다수_수신자를_지원하고_중복_주소를_제거한다() {
		final EmailAddress recipient = new EmailAddress("user@example.com");
		final EmailMessage message = EmailMessage.builder()
			.recipients(List.of(recipient, recipient, new EmailAddress("other@example.com")))
			.subject("  리포트  ")
			.body("본문")
			.attachments(List.of(new EmailAttachment("report.pdf", "application/pdf", new byte[] {1})))
			.build();

		assertThat(message.recipients()).containsExactly(recipient, new EmailAddress("other@example.com"));
		assertThat(message.subject()).isEqualTo("리포트");
		assertThat(message.attachments()).hasSize(1);
	}

	@Test
	void 필수_메시지_정보가_없으면_예외가_발생한다() {
		assertThatThrownBy(() -> new EmailMessage(null, "제목", "본문", List.of()))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailMessage(List.of(), "제목", "본문", List.of()))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailMessage(
			List.of(new EmailAddress("user@example.com")), "", "본문", List.of()))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailMessage(
			List.of(new EmailAddress("user@example.com")), "제목", "", List.of()))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "EMAL00002");
		assertThatThrownBy(() -> new EmailMessage(
			java.util.Arrays.asList(new EmailAddress("user@example.com"), null), "제목", "본문", List.of()))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailMessage(
			List.of(new EmailAddress("user@example.com")), "제목", "본문", java.util.Arrays.asList((EmailAttachment)null)))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "EMAL00003");
	}

	@Test
	void 수신자와_제목_본문의_최대_길이를_검증한다() {
		final List<EmailAddress> recipients = IntStream.rangeClosed(0, EmailMessage.MAX_RECIPIENT_COUNT)
			.mapToObj(index -> new EmailAddress("user" + index + "@example.com"))
			.toList();

		assertThatThrownBy(() -> new EmailMessage(recipients, "제목", "본문", List.of()))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "EMAL00006");
		assertThatThrownBy(() -> new EmailMessage(
			List.of(new EmailAddress("user@example.com")), "가".repeat(201), "본문", List.of()))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "EMAL00007");
		assertThatThrownBy(() -> new EmailMessage(
			List.of(new EmailAddress("user@example.com")), "제목", "가".repeat(100_001), List.of()))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "EMAL00008");
	}
}
