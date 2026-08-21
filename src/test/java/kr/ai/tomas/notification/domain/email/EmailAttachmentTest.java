package kr.ai.tomas.notification.domain.email;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.notification.domain.email.exception.EmailException;

class EmailAttachmentTest {
	@Test
	void 첨부파일_내용은_외부_변경으로부터_보호한다() {
		final byte[] source = {1, 2, 3};
		final EmailAttachment attachment = new EmailAttachment("report.pdf", "application/pdf", source);
		source[0] = 9;
		final byte[] returned = attachment.content();
		returned[1] = 9;

		assertThat(attachment.content()).containsExactly(1, 2, 3);
		assertThat(attachment.contentType()).isEqualTo("application/pdf");
	}

	@Test
	void 첨부파일_정보가_올바르지_않으면_예외가_발생한다() {
		assertThatThrownBy(() -> new EmailAttachment("", "application/pdf", new byte[] {1}))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailAttachment("report.pdf", "", new byte[] {1}))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailAttachment("report.pdf", "application/pdf", null))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailAttachment("report.pdf", "application/pdf", new byte[0]))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "NOTI00003");
		assertThatThrownBy(() -> new EmailAttachment("../report.pdf", "application/pdf", new byte[] {1}))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailAttachment("report\\file.pdf", "application/pdf", new byte[] {1}))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailAttachment(".", "application/pdf", new byte[] {1}))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailAttachment("..", "application/pdf", new byte[] {1}))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailAttachment("a".repeat(256), "application/pdf", new byte[] {1}))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailAttachment("report.pdf", "invalid", new byte[] {1}))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailAttachment("report.pdf", "*/*", new byte[] {1}))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailAttachment("report.pdf", "application/*", new byte[] {1}))
			.isInstanceOf(EmailException.class);
		assertThatThrownBy(() -> new EmailAttachment(
			"report.pdf", "application/pdf", new byte[EmailAttachment.MAX_CONTENT_SIZE_BYTES + 1]))
			.isInstanceOf(EmailException.class)
			.hasFieldOrPropertyWithValue("code", "NOTI00009");
	}
}
