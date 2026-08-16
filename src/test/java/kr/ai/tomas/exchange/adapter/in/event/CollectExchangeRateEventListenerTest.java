package kr.ai.tomas.exchange.adapter.in.event;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.time.Instant;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.exchange.application.port.in.FindExchangeRateUseCase;
import kr.ai.tomas.exchange.application.service.FindExchangeRateServiceTest;
import kr.ai.tomas.exchange.event.ExchangeRateCollectedEvent;
import kr.ai.tomas.exchange.event.ExchangeRateRequestedEvent;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class CollectExchangeRateEventListenerTest {
	@Test
	void 환율_요청_이벤트를_완료_이벤트로_변환한다() {
		/* given */
		final FindExchangeRateUseCase useCase = mock(FindExchangeRateUseCase.class);
		when(useCase.findExchangeRate(any())).thenReturn(FindExchangeRateServiceTest.rate());
		final EventTrace trace = trace();
		final EventTraceContext context = new EventTraceContext();
		context.push(trace.next());
		final CollectExchangeRateEventListener listener = new CollectExchangeRateEventListener(useCase, context);
		final ExchangeRateRequestedEvent request = ExchangeRateRequestedEvent.builder()
			.trace(trace).requestId("portfolio-request").baseCurrency(Currency.USD).quoteCurrency(Currency.KRW)
			.amount(BigDecimal.ONE).requestedAt(Instant.parse("2026-08-10T02:59:00Z")).build();

		/* when */
		final ExchangeRateCollectedEvent result = listener.collect(request);
		context.pop();

		/* then */
		assertThat(result.requestId()).isEqualTo("portfolio-request");
		assertThat(result.trace()).isEqualTo(trace.next());
		assertThat(result.convertedAmount()).isEqualByComparingTo("1417.40");
		assertThat(result.provider()).isEqualTo("NAVER");
		log.info("Exchange rate event collected. requestId={}, rate={}", result.requestId(), result.rate());
	}

	private static EventTrace trace() {
		return EventTrace.original(new EventId("2026081003000000REPT" + "aaaa-aaaa-aaaaaaaaaaaaaa-aaaaaaaaaaa" + "00"));
	}
}
