package kr.ai.tomas.reporting.adapter.in.event;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;

import org.springframework.context.event.EventListener;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.EventTracePropagation;
import kr.ai.tomas.common.annotation.EventTracked;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.format.Currency;
import kr.ai.tomas.exchange.event.ExchangeRateRequestedEvent;
import kr.ai.tomas.reporting.application.service.PortfolioDataSnapshotRegistry;
import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@RequiredArgsConstructor
@Adapter(type = AdapterType.IN)
public class RequestPortfolioExchangeRateEventListener {
	private final PortfolioDataSnapshotRegistry snapshotRegistry;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;

	/** 포트폴리오를 임시 보관하고 USD/KRW 환율 요청 이벤트를 반환합니다. */
	@EventListener
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.NEXT)
	public ExchangeRateRequestedEvent request(final PortfolioDataCollectedEvent event) {
		snapshotRegistry.save(event);
		log.info("Requesting portfolio exchange rate. requestId={}, reportId={}", event.requestId(), event.reportId());
		return ExchangeRateRequestedEvent.builder()
			.trace(eventTraceContext.current())
			.requestId(event.requestId())
			.baseCurrency(Currency.USD)
			.quoteCurrency(Currency.KRW)
			.amount(BigDecimal.ONE)
			.requestedAt(Instant.now(clock))
			.build();
	}
}
