package kr.ai.tomas.trading.adapter.out.cache.caffeine;

import java.util.Optional;

import org.springframework.stereotype.Component;

import com.github.benmanes.caffeine.cache.Cache;

import kr.ai.tomas.infrastructure.CacheSerializer;
import kr.ai.tomas.trading.application.command.FindMarketScheduleCommand;
import kr.ai.tomas.trading.application.port.out.MarketCalendarCachePort;
import kr.ai.tomas.trading.domain.MarketSchedule;
import lombok.RequiredArgsConstructor;

/**
 * 시장 운영 일정을 시장·기준 일자 단위로 캐시합니다.
 *
 * <p>캐시 키에 기준 일자가 들어가므로 별도의 만료 시간 없이도 날이 바뀌면 새 항목을 사용합니다.
 * 지난 일자의 항목은 캐시의 최대 크기 정책에 따라 밀려납니다.
 */
@RequiredArgsConstructor
@Component
public class MarketCalendarCacheAdapter implements MarketCalendarCachePort {
	private static final String CACHE_KEY_PREFIX = "MARKET_CALENDAR";
	private static final String CACHE_KEY_DELIMITER = ":";

	private final CacheSerializer jacksonCacheSerializer;
	private final Cache<String, byte[]> caffeineCache;

	/**
	 * 캐시된 시장 운영 일정을 조회하고 역직렬화합니다.
	 *
	 * @param command 시장 운영 정보 조회 조건
	 * @return 캐시된 시장 운영 일정, 없으면 빈 값
	 */
	@Override
	public Optional<MarketSchedule> findMarketSchedule(
		final FindMarketScheduleCommand command
	) {
		final byte[] schedule = caffeineCache.getIfPresent(cacheKey(command));
		if (schedule == null) {
			return Optional.empty();
		}
		return Optional.ofNullable(jacksonCacheSerializer.deserialize(schedule, MarketSchedule.class));
	}

	/**
	 * 시장 운영 일정을 직렬화하여 캐시에 저장합니다.
	 *
	 * @param command 시장 운영 정보 조회 조건
	 * @param schedule 저장할 시장 운영 일정
	 * @return 저장한 시장 운영 일정
	 */
	@Override
	public MarketSchedule saveMarketSchedule(
		final FindMarketScheduleCommand command,
		final MarketSchedule schedule
	) {
		caffeineCache.put(cacheKey(command), jacksonCacheSerializer.serialize(schedule));
		return schedule;
	}

	/**
	 * 시장과 기준 일자로 캐시 키를 만듭니다.
	 *
	 * @param command 시장 운영 정보 조회 조건
	 * @return 캐시 키
	 */
	private String cacheKey(
		final FindMarketScheduleCommand command
	) {
		return CACHE_KEY_PREFIX
			+ CACHE_KEY_DELIMITER + command.market().code()
			+ CACHE_KEY_DELIMITER + command.baseDate();
	}
}
