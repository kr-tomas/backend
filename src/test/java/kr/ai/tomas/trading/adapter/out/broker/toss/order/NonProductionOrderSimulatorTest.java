package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.random.RandomGenerator;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;

class NonProductionOrderSimulatorTest {
	private final RandomGenerator randomGenerator = mock(RandomGenerator.class);
	private final NonProductionOrderSimulator simulator = new NonProductionOrderSimulator(randomGenerator);

	@Test
	void 기본_난수_생성기로_시뮬레이터를_생성한다() {
		assertThat(new NonProductionOrderSimulator()).isNotNull();
	}

	@Test
	void 구십구퍼센트_구간이면_성공_응답을_반환한다() {
		when(randomGenerator.nextDouble()).thenReturn(0.01);

		assertThat(simulator.execute(() -> "success")).isEqualTo("success");
	}

	@Test
	void 일퍼센트_구간이면_모의_주문_실패를_반환한다() {
		when(randomGenerator.nextDouble()).thenReturn(0.0099);

		assertThatThrownBy(() -> simulator.execute(() -> "success"))
			.isInstanceOf(TradingException.class)
			.extracting("code")
			.isEqualTo(TradingErrorCode.ORDER_SIMULATION_FAILED.getCode());
	}
}
