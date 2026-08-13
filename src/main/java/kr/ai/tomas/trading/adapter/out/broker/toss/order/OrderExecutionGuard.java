package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import java.util.function.Supplier;

import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Component;

import kr.ai.tomas.trading.adapter.out.broker.config.BrokerProperties;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.RequiredArgsConstructor;

/** 운영에서는 실제 주문을, 비운영에서는 모의 주문을 실행합니다. */
@Component
@RequiredArgsConstructor
public class OrderExecutionGuard {
	private final BrokerProperties brokerProperties;
	private final ObjectProvider<NonProductionOrderSimulator> simulatorProvider;

	public <T> T execute(final Supplier<T> actualOrder, final Supplier<T> simulatedSuccess) {
		final NonProductionOrderSimulator simulator = simulatorProvider.getIfAvailable();
		if (simulator != null) {
			return simulator.execute(simulatedSuccess);
		}
		if (!brokerProperties.isOrderEnabled()) {
			throw new TradingException(TradingErrorCode.ORDER_EXECUTION_DISABLED);
		}
		return actualOrder.get();
	}
}
