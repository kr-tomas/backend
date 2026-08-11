package kr.ai.tomas.reporting.application.port.out;

import java.util.Optional;

import kr.ai.tomas.trading.event.PortfolioDataCollectedEvent;

public interface PortfolioDataSnapshotPort {
	/** 후속 환율 이벤트에서 사용할 포트폴리오 스냅샷을 임시 저장합니다. */
	void save(PortfolioDataCollectedEvent event);

	/** 요청 ID의 스냅샷을 조회와 동시에 제거합니다. */
	Optional<PortfolioDataCollectedEvent> take(String requestId);
}
