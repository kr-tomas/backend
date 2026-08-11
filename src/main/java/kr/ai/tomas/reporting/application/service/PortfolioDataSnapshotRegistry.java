package kr.ai.tomas.reporting.application.service;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

import org.springframework.stereotype.Component;

import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;

/** 환율 이벤트 처리 동안 포트폴리오 스냅샷을 요청 ID로 보관합니다. */
@Component
public class PortfolioDataSnapshotRegistry {
	private final Map<String, PortfolioDataCollectedEvent> snapshots = new ConcurrentHashMap<>();

	public void save(final PortfolioDataCollectedEvent event) {
		snapshots.put(event.requestId(), event);
	}

	public Optional<PortfolioDataCollectedEvent> take(final String requestId) {
		return Optional.ofNullable(snapshots.remove(requestId));
	}
}
