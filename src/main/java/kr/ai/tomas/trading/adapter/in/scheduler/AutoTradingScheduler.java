package kr.ai.tomas.trading.adapter.in.scheduler;

import org.springframework.scheduling.annotation.Scheduled;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.trading.application.command.ExecuteAutoTradingCommand;
import kr.ai.tomas.trading.application.port.in.ExecuteAutoTradingUseCase;
import kr.ai.tomas.trading.application.port.in.FindMarketScheduleUseCase;
import kr.ai.tomas.trading.application.result.MarketScheduleResult;
import kr.ai.tomas.trading.domain.type.Broker;
import lombok.RequiredArgsConstructor;

/** 설정된 시각에 보유 종목 자동매매를 실행하는 스케줄러입니다. */
@RequiredArgsConstructor
@Adapter(type = AdapterType.IN)
public class AutoTradingScheduler {
	private final ExecuteAutoTradingUseCase executeAutoTradingUseCase;
	private final FindMarketScheduleUseCase findMarketScheduleUseCase;
	private final AutoTradingProperties properties;

	/** 자동매매가 켜져 있고 주문을 접수할 수 있는 시장이 있으면 자동매매를 실행합니다. */
	@Scheduled(cron = "${trading.auto-trading.schedule.cron}", zone = "${trading.auto-trading.schedule.zone}")
	public void executeAutoTrading() {
		if (!properties.enabled() || hasNoTradableMarket()) {
			return;
		}

		executeAutoTradingUseCase.executeAutoTrading(new ExecuteAutoTradingCommand(
			Broker.from(properties.broker()), properties.accountSequence(), properties.buyRatio()));
	}

	/**
	 * 주문을 접수할 수 있는 시장이 하나도 없는지 확인합니다.
	 *
	 * <p>회차 단위로만 확인하므로 한국장과 미국장 중 한쪽만 열린 시간에는 닫힌 시장의 종목 주문이 거부될 수 있습니다.
	 * 시장별로 대상 종목을 나눠야 하면 자동매매 실행 조건에 시장을 추가한다.
	 */
	private boolean hasNoTradableMarket() {
		return findMarketScheduleUseCase.findMarketSchedules(null).stream()
			.noneMatch(MarketScheduleResult::tradable);
	}
}
