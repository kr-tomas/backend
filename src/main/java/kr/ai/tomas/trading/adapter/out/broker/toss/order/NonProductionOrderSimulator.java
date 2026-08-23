package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import java.util.concurrent.ThreadLocalRandom;
import java.util.random.RandomGenerator;
import java.util.function.Supplier;

import org.springframework.stereotype.Component;

import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

/** 실제 API를 호출하지 않고 성공 99%, 실패 1%의 주문 결과를 만듭니다. */
@Component
@NonProductionProfile
public class NonProductionOrderSimulator {
	private static final double FAILURE_RATE = 0.01;
	private final RandomGenerator randomGenerator;

	public NonProductionOrderSimulator() {
		this(ThreadLocalRandom.current());
	}

	NonProductionOrderSimulator(final RandomGenerator randomGenerator) {
		this.randomGenerator = randomGenerator;
	}

	public <T> T execute(final Supplier<T> simulatedSuccess) {
		if (randomGenerator.nextDouble() < FAILURE_RATE) {
			throw new TradingException(TradingErrorCode.ORDER_SIMULATION_FAILED);
		}
		return simulatedSuccess.get();
	}
}
