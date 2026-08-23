package kr.ai.tomas.trading.adapter.in.api.market;

import java.time.LocalDate;
import java.util.List;

import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.event.EventServiceCode;
import kr.ai.tomas.common.event.annotation.EventTracePropagation;
import kr.ai.tomas.common.event.annotation.EventTracked;
import kr.ai.tomas.trading.application.command.FindMarketScheduleCommand;
import kr.ai.tomas.trading.application.port.in.FindMarketScheduleUseCase;
import kr.ai.tomas.trading.application.result.MarketScheduleResult;
import kr.ai.tomas.trading.domain.type.Market;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/trading/markets")
@Adapter(type = AdapterType.IN)
public class MarketController {
	private final FindMarketScheduleUseCase findMarketScheduleUseCase;

	/**
	 * 지원하는 모든 시장의 운영 정보를 조회합니다.
	 *
	 * @param date 기준 일자, 없으면 시장 현지의 현재 일자를 사용합니다
	 * @return 시장별 운영 정보 목록
	 */
	@GetMapping
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<MarketSchedulesResponse> findMarketSchedules(
		@RequestParam(required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate date
	) {
		final List<MarketScheduleResult> results = findMarketScheduleUseCase.findMarketSchedules(date);
		return ResponseEntity.ok(MarketSchedulesResponse.from(results));
	}

	/**
	 * 지정한 시장의 운영 정보를 조회합니다.
	 *
	 * @param marketCode 조회할 시장 코드
	 * @param date 기준 일자, 없으면 시장 현지의 현재 일자를 사용합니다
	 * @return 시장 운영 정보
	 */
	@GetMapping("/{marketCode}")
	@EventTracked(serviceCode = EventServiceCode.TRADING, propagation = EventTracePropagation.ORIGINAL)
	public ResponseEntity<MarketScheduleResponse> findMarketSchedule(
		@PathVariable final String marketCode,
		@RequestParam(required = false)
		@DateTimeFormat(iso = DateTimeFormat.ISO.DATE) final LocalDate date
	) {
		final FindMarketScheduleCommand command = new FindMarketScheduleCommand(Market.from(marketCode), date);
		final MarketScheduleResult result = findMarketScheduleUseCase.findMarketSchedule(command);
		return ResponseEntity.ok(MarketScheduleResponse.from(result));
	}
}
