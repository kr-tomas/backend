package kr.ai.tomas.trading.domain;

import static org.assertj.core.api.Assertions.*;

import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalTime;
import java.time.OffsetDateTime;
import java.util.List;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.trading.domain.type.Market;
import kr.ai.tomas.trading.domain.type.MarketSessionType;
import kr.ai.tomas.trading.domain.type.MarketStatus;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class MarketScheduleTest {

	/**
	 * 문자열 시각을 절대 시각으로 변환합니다.
	 *
	 * @param dateTime 오프셋을 포함한 시각 문자열
	 * @return 변환된 절대 시각
	 */
	private static Instant instant(final String dateTime) {
		return OffsetDateTime.parse(dateTime).toInstant();
	}

	/**
	 * 문자열 시각으로 거래 세션을 만듭니다.
	 *
	 * @param type 거래 세션 구분
	 * @param startTime 시작 시각 문자열
	 * @param endTime 종료 시각 문자열
	 * @return 생성된 거래 세션
	 */
	private static MarketSession session(
		final MarketSessionType type,
		final String startTime,
		final String endTime
	) {
		return new MarketSession(type, instant(startTime), instant(endTime));
	}

	/**
	 * 국내 시장의 하루치 운영 일정을 만듭니다.
	 *
	 * @return 국내 시장 운영 일정
	 */
	private static MarketSchedule krSchedule() {
		final MarketDay today = new MarketDay(
			LocalDate.of(2026, 5, 7),
			List.of(
				session(MarketSessionType.PRE_MARKET, "2026-05-07T08:00:00+09:00", "2026-05-07T09:00:00+09:00"),
				session(MarketSessionType.REGULAR_MARKET, "2026-05-07T09:00:00+09:00", "2026-05-07T15:30:00+09:00"),
				session(MarketSessionType.AFTER_MARKET, "2026-05-07T15:30:00+09:00", "2026-05-07T20:00:00+09:00")
			)
		);
		final MarketDay nextBusinessDay = new MarketDay(
			LocalDate.of(2026, 5, 8),
			List.of(session(MarketSessionType.PRE_MARKET, "2026-05-08T08:00:00+09:00", "2026-05-08T09:00:00+09:00"))
		);

		return new MarketSchedule(Market.KR, today, new MarketDay(LocalDate.of(2026, 5, 6), List.of()),
			nextBusinessDay);
	}

	/**
	 * 정규장 시간에는 정규장 상태와 주문 가능 여부를 반환하는지 검증합니다.
	 */
	@Test
	void 정규장_시간이면_정규장_상태를_반환한다() {
		/* given */
		final Instant at = instant("2026-05-07T10:00:00+09:00");
		log.info("정규장 상태 판단을 테스트합니다. at={}", at);

		/* when */
		final MarketStatus status = krSchedule().statusAt(at);

		/* then */
		assertThat(status).isEqualTo(MarketStatus.REGULAR_MARKET);
		assertThat(krSchedule().tradableAt(at)).isTrue();
	}

	/**
	 * 장전 시간에는 장전 상태를 반환하는지 검증합니다.
	 */
	@Test
	void 장전_시간이면_장전_상태를_반환한다() {
		/* given */
		final Instant at = instant("2026-05-07T08:30:00+09:00");
		log.info("장전 상태 판단을 테스트합니다. at={}", at);

		/* when */
		final MarketStatus status = krSchedule().statusAt(at);

		/* then */
		assertThat(status).isEqualTo(MarketStatus.PRE_MARKET);
	}

	/**
	 * 장후 시간에는 장후 상태를 반환하는지 검증합니다.
	 */
	@Test
	void 장후_시간이면_장후_상태를_반환한다() {
		/* given */
		final Instant at = instant("2026-05-07T16:00:00+09:00");
		log.info("장후 상태 판단을 테스트합니다. at={}", at);

		/* when */
		final MarketStatus status = krSchedule().statusAt(at);

		/* then */
		assertThat(status).isEqualTo(MarketStatus.AFTER_MARKET);
	}

	/**
	 * 영업일이지만 거래 세션 밖이면 폐장 상태를 반환하는지 검증합니다.
	 */
	@Test
	void 영업일의_거래_세션_밖이면_폐장_상태를_반환한다() {
		/* given */
		final Instant at = instant("2026-05-07T21:00:00+09:00");
		log.info("폐장 상태 판단을 테스트합니다. at={}", at);

		/* when */
		final MarketSchedule schedule = krSchedule();

		/* then */
		assertThat(schedule.statusAt(at)).isEqualTo(MarketStatus.CLOSED);
		assertThat(schedule.tradableAt(at)).isFalse();
	}

	/**
	 * 휴장일이면 휴장 상태와 빈 정규장 정보를 반환하는지 검증합니다.
	 */
	@Test
	void 휴장일이면_휴장_상태를_반환한다() {
		/* given */
		final Instant at = instant("2026-05-05T10:00:00+09:00");
		final MarketSchedule schedule = new MarketSchedule(
			Market.KR,
			new MarketDay(LocalDate.of(2026, 5, 5), List.of()),
			new MarketDay(LocalDate.of(2026, 5, 4), List.of()),
			new MarketDay(
				LocalDate.of(2026, 5, 6),
				List.of(session(MarketSessionType.REGULAR_MARKET,
					"2026-05-06T09:00:00+09:00", "2026-05-06T15:30:00+09:00"))
			)
		);
		log.info("휴장 상태 판단을 테스트합니다. at={}", at);

		/* when */
		/* then */
		assertThat(schedule.statusAt(at)).isEqualTo(MarketStatus.HOLIDAY);
		assertThat(schedule.tradableAt(at)).isFalse();
		assertThat(schedule.regularMarket()).isEmpty();
		assertThat(schedule.nextOpenAt(at)).contains(instant("2026-05-06T09:00:00+09:00"));
	}

	/**
	 * 기준 일자에 남은 세션이 있으면 그 시각을 다음 개장 시각으로 반환하는지 검증합니다.
	 */
	@Test
	void 기준_일자에_남은_세션이_있으면_그_시각을_다음_개장_시각으로_반환한다() {
		/* given */
		final Instant at = instant("2026-05-07T07:00:00+09:00");
		log.info("당일 다음 개장 시각 조회를 테스트합니다. at={}", at);

		/* when */
		final MarketSchedule schedule = krSchedule();

		/* then */
		assertThat(schedule.nextOpenAt(at)).contains(instant("2026-05-07T08:00:00+09:00"));
		assertThat(schedule.regularMarket()).isPresent();
	}

	/**
	 * 기준 일자에 남은 세션이 없으면 다음 영업일의 개장 시각을 반환하는지 검증합니다.
	 */
	@Test
	void 기준_일자에_남은_세션이_없으면_다음_영업일_개장_시각을_반환한다() {
		/* given */
		final Instant at = instant("2026-05-07T21:00:00+09:00");
		log.info("다음 영업일 개장 시각 조회를 테스트합니다. at={}", at);

		/* when */
		final MarketSchedule schedule = krSchedule();

		/* then */
		assertThat(schedule.nextOpenAt(at)).contains(instant("2026-05-08T08:00:00+09:00"));
	}

	/**
	 * 서머타임 적용 여부와 무관하게 미국 정규장이 현지 09시 30분에 시작하는지 검증합니다.
	 */
	@Test
	void 미국_정규장은_서머타임과_무관하게_현지_시각_기준으로_개장한다() {
		/* given */
		final MarketSchedule summerTime = usSchedule("2026-03-25T22:30:00+09:00", "2026-03-26T05:00:00+09:00");
		final MarketSchedule standardTime = usSchedule("2026-01-07T23:30:00+09:00", "2026-01-08T06:00:00+09:00");
		log.info("미국 시장 서머타임 반영을 테스트합니다. zoneId={}", Market.US.zoneId());

		/* when */
		final LocalTime summerOpenTime = localOpenTime(summerTime);
		final LocalTime standardOpenTime = localOpenTime(standardTime);

		/* then */
		assertThat(summerOpenTime).isEqualTo(LocalTime.of(9, 30));
		assertThat(standardOpenTime).isEqualTo(LocalTime.of(9, 30));
	}

	/**
	 * 미국 시장의 정규장만 담은 운영 일정을 만듭니다.
	 *
	 * @param startTime 정규장 시작 시각 문자열
	 * @param endTime 정규장 종료 시각 문자열
	 * @return 미국 시장 운영 일정
	 */
	private static MarketSchedule usSchedule(
		final String startTime,
		final String endTime
	) {
		final MarketDay today = new MarketDay(
			LocalDate.of(2026, 3, 25),
			List.of(session(MarketSessionType.REGULAR_MARKET, startTime, endTime))
		);

		return new MarketSchedule(Market.US, today, today, today);
	}

	/**
	 * 운영 일정의 정규장 개장 시각을 시장 현지 시각으로 변환합니다.
	 *
	 * @param schedule 변환할 운영 일정
	 * @return 현지 기준 정규장 개장 시각
	 */
	private static LocalTime localOpenTime(final MarketSchedule schedule) {
		return schedule.regularMarket()
			.orElseThrow()
			.startTime()
			.atZone(Market.US.zoneId())
			.toLocalTime();
	}
}
