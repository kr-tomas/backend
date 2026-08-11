package kr.ai.tomas.email.adapter.out.smtp.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "email")
public record EmailProperties(
	String host,
	int port,
	String username,
	String password,
	String senderAddress,
	String senderName,
	boolean auth,
	boolean startTls
) {
}
