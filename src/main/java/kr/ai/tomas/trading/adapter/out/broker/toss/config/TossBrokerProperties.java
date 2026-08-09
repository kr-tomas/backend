package kr.ai.tomas.trading.adapter.out.broker.toss.config;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.context.annotation.Configuration;

import lombok.Getter;

@Getter
@Configuration
public class TossBrokerProperties {
	@Value("${toss.baseUrl:https://openapi.tossinvest.com}")
	private String baseUrl;
	@Value("${toss.clientId}")
	private String clientId;
	@Value("${toss.clientSecret}")
	private String clientSecret;

	@Value("${toss.path.auth:/oauth2/token}")
	private String issueTokenPath;
	@Value("${toss.path.accounts:/api/v1/accounts}")
	private String findAccountsPath;
	@Value("${toss.path.asset.holding:/api/v1/holdings}")
	private String findAssetPath;
	@Value("${toss.path.orderInfo.buyingPower:/api/v1/buying-power}")
	private String findBuyingPowerPath;
}
