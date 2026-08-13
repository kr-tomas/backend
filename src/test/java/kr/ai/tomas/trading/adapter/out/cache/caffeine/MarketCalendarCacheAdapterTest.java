package kr.ai.tomas.trading.adapter.out.cache.caffeine;

import static org.assertj.core.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;

import com.github.benmanes.caffeine.cache.Cache;
import com.github.benmanes.caffeine.cache.Caffeine;

import kr.ai.tomas.infrastructure.cache.serializer.JacksonCacheSerializer;
import kr.ai.tomas.trading.application.command.FindMarketScheduleCommand;
import kr.ai.tomas.trading.domain.MarketDay;
import kr.ai.tomas.trading.domain.MarketSchedule;
import kr.ai.tomas.trading.domain.MarketSession;
import kr.ai.tomas.trading.domain.type.Market;
import kr.ai.tomas.trading.domain.type.MarketSessionType;
import tools.jackson.databind.ObjectMapper;

class MarketCalendarCacheAdapterTest {
	private final Cache<String, byte[]> cache = Caffeine.newBuilder().build();
	private final MarketCalendarCacheAdapter adapter = new MarketCalendarCacheAdapter(
		new JacksonCacheSerializer(new ObjectMapper()),
		cache
	);

	@Test
	void 캐시에_일정이_없으면_빈_값을_반환한다() {
		assertThat(adapter.findMarketSchedule(command())).isEmpty();
	}

	@Test
	void 시장과_기준_일자로_일정을_캐시한다() {
		/* given */
		final FindMarketScheduleCommand command = command();
		final MarketSchedule schedule = schedule();

		/* when */
		final MarketSchedule saved = adapter.saveMarketSchedule(command, schedule);

		/* then */
		assertThat(saved).isEqualTo(schedule);
		assertThat(adapter.findMarketSchedule(command)).contains(schedule);
		assertThat(cache.getIfPresent("MARKET_CALENDAR:KR:2026-05-07")).isNotNull();
	}

	private FindMarketScheduleCommand command() {
		return new FindMarketScheduleCommand(Market.KR, LocalDate.of(2026, 5, 7));
	}

	private MarketSchedule schedule() {
		final MarketDay day = new MarketDay(
			LocalDate.of(2026, 5, 7),
			List.of(new MarketSession(
				MarketSessionType.REGULAR_MARKET,
				Instant.parse("2026-05-07T00:00:00Z"),
				Instant.parse("2026-05-07T06:30:00Z")
			))
		);
		return new MarketSchedule(Market.KR, day, day, day);
	}
}
