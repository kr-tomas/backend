package kr.ai.tomas.trading.domain.type;

public record Broker(
	String code
) {
	public static final Broker TOSS = new Broker("TOSS");
}