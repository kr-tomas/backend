package kr.ai.tomas.exchange.adapter.in.event;

import org.springframework.context.event.EventListener;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.EventTracePropagation;
import kr.ai.tomas.common.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.application.port.in.FindExchangeRateUseCase;
import kr.ai.tomas.exchange.domain.ExchangeRate;
import kr.ai.tomas.exchange.event.ExchangeRateCollectedEvent;
import kr.ai.tomas.exchange.event.ExchangeRateRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Adapter(type = AdapterType.IN)
public class CollectExchangeRateEventListener {
	private final FindExchangeRateUseCase findExchangeRateUseCase;
	private final EventTraceContext eventTraceContext;

	/** 환율 요청 이벤트를 조회하고 완료 이벤트를 반환합니다. */
	@EventListener
	@EventTracked(serviceCode = EventServiceCode.EXCHANGE, propagation = EventTracePropagation.NEXT)
	public ExchangeRateCollectedEvent collect(final ExchangeRateRequestedEvent event) {
		log.info("Collecting exchange rate. requestId={}, baseCurrency={}, quoteCurrency={}, amount={}",
			event.requestId(), event.baseCurrency(), event.quoteCurrency(), event.amount());
		final ExchangeRate rate = findExchangeRateUseCase.findExchangeRate(
			new FindExchangeRateCommand(event.baseCurrency(), event.quoteCurrency(), event.amount()));
		return ExchangeRateCollectedEvent.builder()
			.trace(eventTraceContext.current())
			.requestId(event.requestId())
			.baseCurrency(rate.baseCurrency())
			.quoteCurrency(rate.quoteCurrency())
			.baseAmount(rate.baseAmount())
			.convertedAmount(rate.convertedAmount())
			.rate(rate.rate())
			.quotedAt(rate.quotedAt())
			.provider(rate.provider())
			.build();
	}
}
