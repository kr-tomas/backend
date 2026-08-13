package kr.ai.tomas.trading.adapter.out.broker.toss.order;

import org.springframework.stereotype.Component;

import kr.ai.tomas.trading.adapter.out.broker.config.BrokerProperties;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import lombok.RequiredArgsConstructor;

/**
 * 주문 API 진입 시점에 실행 차단 스위치를 확인합니다.
 *
 * <p>실거래이고 Sandbox 환경이 없어 의도하지 않은 주문 실행을 막기 위해, 실제 증권사 호출 이전 Adapter 진입
 * 시점에 이 가드를 거치게 한다. 운영 기본값은 비활성화이며 {@code broker.order.enabled}로 제어한다.
 */
@Component
@RequiredArgsConstructor
public class OrderExecutionGuard {
	private final BrokerProperties brokerProperties;

	/**
	 * 주문 실행이 활성화되어 있는지 확인합니다.
	 *
	 * @throws TradingException 주문 실행이 비활성화된 경우
	 */
	public void ensureEnabled() {
		if (!brokerProperties.isOrderEnabled()) {
			throw new TradingException(TradingErrorCode.ORDER_EXECUTION_DISABLED);
		}
	}
}
