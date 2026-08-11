package kr.ai.tomas.email.adapter.out.smtp.config;

import java.util.Properties;

import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.JavaMailSenderImpl;

@Configuration
@EnableConfigurationProperties(EmailProperties.class)
public class EmailConfig {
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
		return sender;
	}
}
