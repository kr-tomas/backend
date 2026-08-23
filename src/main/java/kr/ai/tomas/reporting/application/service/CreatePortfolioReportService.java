package kr.ai.tomas.reporting.application.service;

import java.time.Clock;
import java.time.Instant;

import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.event.ReliableEventPublisher;
import kr.ai.tomas.reporting.application.port.in.CreatePortfolioReportUseCase;
import kr.ai.tomas.reporting.application.result.PortfolioReportRequestResult;
import kr.ai.tomas.reporting.application.result.ReportRequestStatus;
import kr.ai.tomas.trading.event.BrokerSnapshot;
import kr.ai.tomas.trading.event.PortfolioDataRequestedEvent;
import lombok.RequiredArgsConstructor;

@UseCase
@RequiredArgsConstructor
public class CreatePortfolioReportService implements CreatePortfolioReportUseCase {
	private final ReliableEventPublisher eventPublisher;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;

	/** 포트폴리오 데이터 조회 이벤트를 발행하고 PDF 생성 결과를 반환합니다. */
	@Override
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.REQUIRED)
	public PortfolioReportRequestResult createPortfolioReport(final String brokerCode, final int accountSequence) {
		final Instant requestedAt = Instant.now(clock);
		final EventTrace trace = eventTraceContext.current();
		final String requestId = trace.orgEventIdValue();

		eventPublisher.publishAsync(PortfolioDataRequestedEvent.builder()
			.trace(trace)
			.requestId(requestId)
			.broker(new BrokerSnapshot(brokerCode))
			.accountSequence(accountSequence)
			.requestedAt(requestedAt)
			.build());

		return PortfolioReportRequestResult.builder()
			.orgEventId(trace.orgEventIdValue())
			.trzEventId(trace.trzEventIdValue())
			.requestId(requestId)
			.brokerCode(brokerCode)
			.accountSequence(accountSequence)
			.status(ReportRequestStatus.ACCEPTED)
			.requestedAt(requestedAt)
			.build();
	}
}
