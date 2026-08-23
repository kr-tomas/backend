package kr.ai.tomas.trading.adapter.in.scheduler;

import org.springframework.scheduling.annotation.Scheduled;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.adapter.in.scheduler.config.AutoTradingProperties;
import kr.ai.tomas.trading.application.port.in.ExecuteAutoTradingUseCase;
import kr.ai.tomas.trading.application.port.in.FindMarketScheduleUseCase;
import kr.ai.tomas.trading.domain.type.Market;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;

/** 미국장 보유 종목 자동매매를 실행하는 스케줄러입니다. */
@Adapter(type = AdapterType.IN)
public class UnitedStatesAutoTradingScheduler extends AutoTradingScheduler {
	public UnitedStatesAutoTradingScheduler(
		final ExecuteAutoTradingUseCase executeAutoTradingUseCase,
		final FindMarketScheduleUseCase findMarketScheduleUseCase,
		final AutoTradingProperties properties,
		final FindCustomerConfigurationUseCase findCustomerConfigurationUseCase
	) {
		super(executeAutoTradingUseCase, findMarketScheduleUseCase, properties, findCustomerConfigurationUseCase);
	}

	/** 미국장 실행 주기마다 미국 시장 보유 종목의 자동매매를 실행합니다. */
	@Scheduled(
		cron = "${trading.auto-trading.united-states.cron}",
		zone = "${trading.auto-trading.united-states.zone}"
	)
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public void executeAutoTrading() {
		executeAutoTrading(Market.US, properties().unitedStates());
	}
}
