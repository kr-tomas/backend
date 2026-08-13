package kr.ai.tomas.trading.adapter.out.broker.toss.market;

import java.time.Instant;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;
import java.util.stream.Stream;

import com.fasterxml.jackson.annotation.JsonProperty;

import kr.ai.tomas.trading.domain.MarketDay;
import kr.ai.tomas.trading.domain.MarketSchedule;
import kr.ai.tomas.trading.domain.MarketSession;
import kr.ai.tomas.trading.domain.exception.TradingErrorCode;
import kr.ai.tomas.trading.domain.exception.TradingException;
import kr.ai.tomas.trading.domain.type.Market;
import kr.ai.tomas.trading.domain.type.MarketSessionType;

/**
 * 토스증권 미국 시장 캘린더 응답입니다.
 *
 * <p>네 세션은 각각 휴장 시 {@code null}로 내려오며, 휴장일이면 네 세션이 모두 {@code null}입니다.
 *
 * @param calendar 전일·당일·익일 영업일 정보
 */
public record TossUsMarketCalendarResponse(
	@JsonProperty("result")
	TossUsMarketCalendar calendar
) {
	/**
	 * 토스증권 미국 시장 캘린더를 시장 운영 일정으로 변환합니다.
	 *
	 * @return 변환된 미국 시장 운영 일정
	 * @throws TradingException 응답에 시장 운영 일정이 없는 경우
	 */
	public MarketSchedule toSchedule() {
		if (calendar == null || calendar.today() == null) {
			throw new TradingException(TradingErrorCode.MARKET_CALENDAR_NOT_FOUND);
		}

		return new MarketSchedule(
			Market.US,
			calendar.today().toMarketDay(),
			calendar.previousBusinessDay().toMarketDay(),
			calendar.nextBusinessDay().toMarketDay()
		);
	}

	record TossUsMarketCalendar(
		TossUsMarketDay today,
		TossUsMarketDay previousBusinessDay,
		TossUsMarketDay nextBusinessDay
	) {
	}

	record TossUsMarketDay(
		LocalDate date,
		TossUsSession dayMarket,
		TossUsSession preMarket,
		TossUsSession regularMarket,
		TossUsSession afterMarket
	) {
		/**
		 * 미국 영업일 정보를 시장 일자 정보로 변환합니다.
		 *
		 * @return 변환된 시장 일자 정보, 휴장일이면 거래 세션이 비어 있습니다
		 */
		MarketDay toMarketDay() {
			final List<MarketSession> sessions = Stream.of(
					TossUsSession.toSession(MarketSessionType.DAY_MARKET, dayMarket),
					TossUsSession.toSession(MarketSessionType.PRE_MARKET, preMarket),
					TossUsSession.toSession(MarketSessionType.REGULAR_MARKET, regularMarket),
					TossUsSession.toSession(MarketSessionType.AFTER_MARKET, afterMarket)
				)
				.flatMap(Optional::stream)
				.toList();

			return new MarketDay(date, sessions);
		}
	}

	record TossUsSession(
		Instant startTime,
		Instant endTime
	) {
		/**
		 * 토스증권 세션을 지정한 구분의 거래 세션으로 변환합니다.
		 *
		 * @param type 거래 세션 구분
		 * @param session 토스증권 세션, 휴장이면 {@code null}
		 * @return 변환된 거래 세션, 휴장이면 빈 값
		 */
		static Optional<MarketSession> toSession(
			final MarketSessionType type,
			final TossUsSession session
		) {
			return Optional.ofNullable(session)
				.map(value -> new MarketSession(type, value.startTime(), value.endTime()));
		}
	}
}
