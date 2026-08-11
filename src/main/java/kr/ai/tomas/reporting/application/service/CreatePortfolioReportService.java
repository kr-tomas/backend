package kr.ai.tomas.reporting.application.service;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.time.Clock;
import java.time.Instant;

import org.springframework.context.ApplicationEventPublisher;

import kr.ai.tomas.common.annotation.EventTracePropagation;
import kr.ai.tomas.common.annotation.EventTracked;
import kr.ai.tomas.common.annotation.UseCase;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.reporting.application.port.in.CreatePortfolioReportUseCase;
import kr.ai.tomas.reporting.application.result.PortfolioReportResult;
import kr.ai.tomas.reporting.domain.exception.ReportingException;
import kr.ai.tomas.trading.event.BrokerSnapshot;
import kr.ai.tomas.trading.event.PortfolioDataRequestedEvent;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@UseCase
@RequiredArgsConstructor
public class CreatePortfolioReportService implements CreatePortfolioReportUseCase {
	private final ApplicationEventPublisher eventPublisher;
	private final PortfolioReportCompletionRegistry completionRegistry;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;

	/** 포트폴리오 데이터 조회 이벤트를 발행하고 PDF 생성 결과를 반환합니다. */
	@Override
	@EventTracked(serviceCode = EventServiceCode.REPORTING, propagation = EventTracePropagation.ORIGINAL)
	public PortfolioReportResult createPortfolioReport(final String brokerCode, final int accountSequence) {
		final Instant requestedAt = Instant.now(clock);
		final EventTrace trace = eventTraceContext.current();
		final String requestId = trace.orgEventId().value();
		log.info("Publishing portfolio report request. orgEventId={}, trzEventId={}, requestId={}, broker={}, "
				+ "accountSequence={}", trace.orgEventId(), trace.trzEventId(), requestId, brokerCode, accountSequence);

		eventPublisher.publishEvent(PortfolioDataRequestedEvent.builder()
			.trace(trace)
			.requestId(requestId)
			.broker(new BrokerSnapshot(brokerCode))
			.accountSequence(accountSequence)
			.requestedAt(requestedAt)
			.build());

		final PortfolioReportResult result = completionRegistry.find(requestId)
			.orElseThrow(() -> new ReportingException(PORTFOLIO_REPORT_NOT_COMPLETED));
		log.info("Portfolio report completed. reportId={}, pdfFileName={}, pdfSizeInBytes={}",
			result.reportId(), result.pdfFileName(), result.pdfSizeInBytes());
		return result;
	}
}
