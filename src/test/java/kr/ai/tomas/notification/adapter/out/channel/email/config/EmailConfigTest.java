package kr.ai.tomas.notification.adapter.out.channel.email.config;

import static org.assertj.core.api.Assertions.*;

import org.junit.jupiter.api.Test;
import org.springframework.mail.javamail.JavaMailSenderImpl;

class EmailConfigTest {
	/** SMTP 접속 정보와 세 가지 타임아웃을 Java Mail 설정에 적용하는지 검증합니다. */
	@Test
	void SMTP_설정과_타임아웃을_적용한다() {
		final EmailProperties properties = new EmailProperties(
			"smtp.example.com", 587, "user", "password", "sender@example.com", "TOMAS",
			true, true, 3000, 4000, 5000);

		final JavaMailSenderImpl sender = (JavaMailSenderImpl)new EmailConfig().javaMailSender(properties);

		assertThat(sender.getHost()).isEqualTo("smtp.example.com");
		assertThat(sender.getPort()).isEqualTo(587);
		assertThat(sender.getUsername()).isEqualTo("user");
		assertThat(sender.getPassword()).isEqualTo("password");
		assertThat(sender.getJavaMailProperties())
			.containsEntry("mail.smtp.auth", true)
			.containsEntry("mail.smtp.starttls.enable", true)
			.containsEntry("mail.smtp.connectiontimeout", 3000)
			.containsEntry("mail.smtp.timeout", 4000)
			.containsEntry("mail.smtp.writetimeout", 5000);
	}
}
