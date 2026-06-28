package kr.ai.tomas.trading.application.result;

import java.util.List;

import kr.ai.tomas.trading.domain.type.Broker;

public record BrokerAccountResult(
	Broker broker,
	List<String> accountNumber
) {
}