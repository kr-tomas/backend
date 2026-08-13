package kr.ai.tomas.trading.application.service;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import kr.ai.tomas.trading.application.command.FindMarketScheduleCommand;
import kr.ai.tomas.trading.application.port.out.MarketCalendarCachePort;
import kr.ai.tomas.trading.application.port.out.MarketCalendarPort;
import kr.ai.tomas.trading.application.result.MarketScheduleResult;
import kr.ai.tomas.trading.domain.MarketDay;
import kr.ai.tomas.trading.domain.MarketSchedule;
import kr.ai.tomas.trading.domain.MarketSession;
import kr.ai.tomas.trading.domain.type.Market;
import kr.ai.tomas.trading.domain.type.MarketSessionType;
import kr.ai.tomas.trading.domain.type.MarketStatus;
import lombok.extern.slf4j.Slf4j;

@Slf4j
@ExtendWith(MockitoExtension.class)
class FindMarketScheduleServiceTest {
	private static final Instant NOW = OffsetDateTime.parse("2026-05-07T10:00:00+09:00").toInstant();

	private final Clock clock = Clock.fixed(NOW, ZoneOffset.UTC);

	@Mock
	private MarketCalendarPort marketCalendarPort;
	@Mock
	private MarketCalendarCachePort marketCalendarCachePort;

	/**
	 * 테스트에 사용할 시장 운영 정보 서비스를 생성합니다.
	 *
	 * @return 시장 운영 정보 서비스
	 */
	private FindMarketScheduleService service() {
		return new FindMarketScheduleService(marketCalendarPort, marketCalendarCachePort, clock);
	}

	/**
	 * 지정한 시장의 국내 정규장 운영 일정을 만듭니다.
	 *
	 * @param market 대상 시장
	 * @return 정규장만 운영하는 시장 운영 일정
	 */
	private static MarketSchedule schedule(final Market market) {
		final MarketDay today = new MarketDay(
			LocalDate.of(2026, 5, 7),
			List.of(new MarketSession(
				MarketSessionType.REGULAR_MARKET,
				OffsetDateTime.parse("2026-05-07T09:00:00+09:00").toInstant(),
				OffsetDateTime.parse("2026-05-07T15:30:00+09:00").toInstant()
			))
		);

		return new MarketSchedule(market, today, today, today);
	}

	/**
	 * 캐시에 없으면 외부에서 조회하고 캐시에 저장하는지 검증합니다.
	 */
	@Test
	void 캐시에_시장_운영_일정이_없으면_외부에서_조회하고_캐시에_저장한다() {
		/* given */
		final FindMarketScheduleCommand command = new FindMarketScheduleCommand(
			Market.KR,
			LocalDate.of(2026, 5, 7)
		);
		final MarketSchedule schedule = schedule(Market.KR);
		when(marketCalendarCachePort.findMarketSchedule(command)).thenReturn(Optional.empty());
		when(marketCalendarPort.findMarketSchedule(command)).thenReturn(schedule);
		when(marketCalendarCachePort.saveMarketSchedule(command, schedule)).thenReturn(schedule);
		log.info("캐시 미적중 조회를 테스트합니다. market={}, baseDate={}", command.market(), command.baseDate());

		/* when */
		final MarketScheduleResult result = service().findMarketSchedule(command);

		/* then */
		assertThat(result.marketCode()).isEqualTo("KR");
		assertThat(result.country()).isEqualTo("KR");
		assertThat(result.zoneId()).isEqualTo("Asia/Seoul");
		assertThat(result.baseDate()).isEqualTo(LocalDate.of(2026, 5, 7));
		assertThat(result.businessDay()).isTrue();
		assertThat(result.status()).isEqualTo(MarketStatus.REGULAR_MARKET.name());
		assertThat(result.tradable()).isTrue();
		assertThat(result.regularOpenAt()).isEqualTo(OffsetDateTime.parse("2026-05-07T09:00:00+09:00").toInstant());
		assertThat(result.regularCloseAt()).isEqualTo(OffsetDateTime.parse("2026-05-07T15:30:00+09:00").toInstant());
		assertThat(result.nextOpenAt()).isNull();
		verify(marketCalendarCachePort).saveMarketSchedule(command, schedule);
	}

	/**
	 * 캐시에 있으면 외부를 조회하지 않는지 검증합니다.
	 */
	@Test
	void 캐시에_시장_운영_일정이_있으면_외부를_조회하지_않는다() {
		/* given */
		final FindMarketScheduleCommand command = new FindMarketScheduleCommand(
			Market.KR,
			LocalDate.of(2026, 5, 7)
		);
		when(marketCalendarCachePort.findMarketSchedule(command)).thenReturn(Optional.of(schedule(Market.KR)));
		log.info("캐시 적중 조회를 테스트합니다. market={}", command.market());

		/* when */
		final MarketScheduleResult result = service().findMarketSchedule(command);

		/* then */
		assertThat(result.status()).isEqualTo(MarketStatus.REGULAR_MARKET.name());
		verify(marketCalendarPort, never()).findMarketSchedule(any());
		verify(marketCalendarCachePort, never()).saveMarketSchedule(any(), any());
	}

	/**
	 * 기준 일자가 없으면 시장 현지 일자로 채워 조회하는지 검증합니다.
	 */
	@Test
	void 기준_일자가_없으면_시장_현지_일자로_조회한다() {
		/* given */
		final FindMarketScheduleCommand command = new FindMarketScheduleCommand(Market.US, null);
		when(marketCalendarCachePort.findMarketSchedule(any())).thenReturn(Optional.of(schedule(Market.US)));
		log.info("기준 일자 보정을 테스트합니다. market={}, now={}", command.market(), NOW);

		/* when */
		service().findMarketSchedule(command);

		/* then */
		final ArgumentCaptor<FindMarketScheduleCommand> commandCaptor =
			ArgumentCaptor.forClass(FindMarketScheduleCommand.class);
		verify(marketCalendarCachePort).findMarketSchedule(commandCaptor.capture());
		assertThat(commandCaptor.getValue().baseDate()).isEqualTo(LocalDate.of(2026, 5, 6));
	}

	/**
	 * 목록 조회가 지원하는 모든 시장을 조회하는지 검증합니다.
	 */
	@Test
	void 목록을_조회하면_지원하는_모든_시장의_운영_정보를_반환한다() {
		/* given */
		final LocalDate baseDate = LocalDate.of(2026, 5, 7);
		when(marketCalendarCachePort.findMarketSchedule(any()))
			.thenAnswer(invocation -> {
				final FindMarketScheduleCommand command = invocation.getArgument(0);
				return Optional.of(schedule(command.market()));
			});
		log.info("시장 목록 조회를 테스트합니다. baseDate={}", baseDate);

		/* when */
		final List<MarketScheduleResult> results = service().findMarketSchedules(baseDate);

		/* then */
		assertThat(results)
			.extracting(MarketScheduleResult::marketCode)
			.containsExactly("KR", "US");
		verify(marketCalendarCachePort, times(2)).findMarketSchedule(any());
	}
}
