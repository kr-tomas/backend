package kr.ai.tomas.trading.adapter.in.scheduler;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.trading.adapter.in.scheduler.config.AutoTradingProperties.MarketOption;
import kr.ai.tomas.trading.adapter.in.scheduler.config.AutoTradingProperties;
import kr.ai.tomas.trading.application.command.ExecuteAutoTradingCommand;
import kr.ai.tomas.trading.application.command.FindMarketScheduleCommand;
import kr.ai.tomas.trading.application.port.in.ExecuteAutoTradingUseCase;
import kr.ai.tomas.trading.application.port.in.FindMarketScheduleUseCase;
import kr.ai.tomas.trading.domain.type.Market;
import kr.ai.tomas.agent.domain.type.LlmProvider;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import lombok.RequiredArgsConstructor;

/**
 * 시장별 자동매매 스케줄러가 공통으로 사용하는 실행 규칙입니다.
 *
 * <p>한국장과 미국장은 개장 시간과 휴장일이 다르므로 시장마다 별도 스케줄러가 이 규칙을 사용합니다.
 */
@RequiredArgsConstructor
abstract class AutoTradingScheduler {
	private final ExecuteAutoTradingUseCase executeAutoTradingUseCase;
	private final FindMarketScheduleUseCase findMarketScheduleUseCase;
	private final AutoTradingProperties properties;
	private final FindCustomerConfigurationUseCase findCustomerConfigurationUseCase;

	/** 해당 시장의 자동매매가 켜져 있고 주문을 접수할 수 있으면 자동매매를 실행합니다. */
	protected void executeAutoTrading(final Market market, final MarketOption option) {
		if (!option.enabled() || !isTradable(market)) {
			return;
		}

		final var setting = findCustomerConfigurationUseCase.findLatestAutoTradingSetting();
		executeAutoTradingUseCase.executeAutoTrading(new ExecuteAutoTradingCommand(
			ObjectId.of(properties.accountId()), properties.buyRatio(), market,
			LlmProvider.from(setting.provider())));
	}

	/** 자동매매 설정을 반환합니다. */
	protected AutoTradingProperties properties() {
		return properties;
	}

	/** 해당 시장이 주문을 접수할 수 있는 상태인지 확인합니다. */
	private boolean isTradable(final Market market) {
		return findMarketScheduleUseCase
			.findMarketSchedule(new FindMarketScheduleCommand(market, null))
			.tradable();
	}
}
