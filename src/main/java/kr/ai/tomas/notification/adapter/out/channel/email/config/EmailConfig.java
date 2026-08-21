package kr.ai.tomas.notification.adapter.out.channel.email.config;

import java.util.Properties;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

/** SMTP 서버 연결 설정을 기반으로 Java Mail 전송기를 구성합니다. */
@Configuration
@EnableConfigurationProperties(EmailProperties.class)
public class EmailConfig {
	/**
	 * SMTP 서버 정보와 인증·STARTTLS 설정이 적용된 메일 전송기를 생성합니다.
	 *
	 * @param properties 이메일 SMTP 설정
	 * @return 애플리케이션에서 사용할 Java Mail 전송기
	 */
	@Bean
	JavaMailSender javaMailSender(final EmailProperties properties) {
		final JavaMailSenderImpl sender = new JavaMailSenderImpl();
		sender.setHost(properties.host());
		sender.setPort(properties.port());
		sender.setUsername(properties.username());
		sender.setPassword(properties.password());
		final Properties mailProperties = sender.getJavaMailProperties();
		mailProperties.put("mail.smtp.auth", properties.auth());
		mailProperties.put("mail.smtp.starttls.enable", properties.startTls());
		mailProperties.put("mail.smtp.connectiontimeout", properties.connectionTimeoutMillis());
		mailProperties.put("mail.smtp.timeout", properties.readTimeoutMillis());
		mailProperties.put("mail.smtp.writetimeout", properties.writeTimeoutMillis());
		return sender;
	}
}
