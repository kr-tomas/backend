package kr.ai.tomas.trading.adapter.out.broker.toss.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

@Getter
@Configuration
public class TossBrokerProperties {
	@Value("${toss.baseUrl}")
	private String baseUrl;
	@Value("${toss.clientId}")
	private String clientId;
	@Value("${toss.clientSecret}")
	private String clientSecret;

	@Value("${toss.path.auth}")
	private String issueTokenPath;
	@Value("${toss.path.accounts}")
	private String findAccountsPath;
}