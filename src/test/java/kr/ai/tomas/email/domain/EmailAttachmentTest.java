package kr.ai.tomas.email.domain;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.email.domain.exception.EmailException;

class EmailAttachmentTest {
	@Test
	void 첨부파일_내용은_외부_변경으로부터_보호한다() {
		final byte[] source = {1, 2, 3};
		final EmailAttachment attachment = new EmailAttachment("report.pdf", "application/pdf", source);
		source[0] = 9;
		final byte[] returned = attachment.content();
		returned[1] = 9;

		assertThat(attachment.content()).containsExactly(1, 2, 3);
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
			.hasFieldOrPropertyWithValue("code", "EMAL00003");
	}
}
