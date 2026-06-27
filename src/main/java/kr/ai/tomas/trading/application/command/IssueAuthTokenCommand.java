package kr.ai.tomas.trading.application.command;

public record IssueAuthTokenCommand(
	String clientId,
	String clientSecret,
	String grantType
) {
}