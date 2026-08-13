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
 * 토스증권 국내 시장 캘린더 응답입니다.
 *
 * <p>거래 가능 시간은 통합 모드(KRX+NXT) 기준이며 특수장은 제외됩니다. 휴장한 세션은 {@code null}로 내려옵니다.
 *
 * @param calendar 전일·당일·익일 영업일 정보
 */
public record TossKrMarketCalendarResponse(
	@JsonProperty("result")
	TossKrMarketCalendar calendar
) {
	/**
	 * 토스증권 국내 시장 캘린더를 시장 운영 일정으로 변환합니다.
	 *
	 * @return 변환된 국내 시장 운영 일정
	 * @throws TradingException 응답에 시장 운영 일정이 없는 경우
	 */
	public MarketSchedule toSchedule() {
		if (calendar == null || calendar.today() == null) {
			throw new TradingException(TradingErrorCode.MARKET_CALENDAR_NOT_FOUND);
		}

		return new MarketSchedule(
			Market.KR,
			calendar.today().toMarketDay(),
			calendar.previousBusinessDay().toMarketDay(),
			calendar.nextBusinessDay().toMarketDay()
		);
	}

	record TossKrMarketCalendar(
		TossKrMarketDay today,
		TossKrMarketDay previousBusinessDay,
		TossKrMarketDay nextBusinessDay
	) {
	}

	record TossKrMarketDay(
		LocalDate date,
		TossIntegratedHour integrated
	) {
		/**
		 * 국내 영업일 정보를 시장 일자 정보로 변환합니다.
		 *
		 * @return 변환된 시장 일자 정보, 휴장일이면 거래 세션이 비어 있습니다
		 */
		MarketDay toMarketDay() {
			if (integrated == null) {
				return new MarketDay(date, List.of());
			}
			return new MarketDay(date, integrated.toSessions());
		}
	}

	record TossIntegratedHour(
		TossKrSession preMarket,
		TossKrSession regularMarket,
		TossKrSession afterMarket
	) {
		/**
		 * 휴장하지 않은 세션만 거래 세션 목록으로 변환합니다.
		 *
		 * @return 변환된 거래 세션 목록
		 */
		List<MarketSession> toSessions() {
			return Stream.of(
					TossKrSession.toSession(MarketSessionType.PRE_MARKET, preMarket),
					TossKrSession.toSession(MarketSessionType.REGULAR_MARKET, regularMarket),
					TossKrSession.toSession(MarketSessionType.AFTER_MARKET, afterMarket)
				)
				.flatMap(Optional::stream)
				.toList();
		}
	}

	record TossKrSession(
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
			final TossKrSession session
		) {
			return Optional.ofNullable(session)
				.map(value -> new MarketSession(type, value.startTime(), value.endTime()));
		}
	}
}
