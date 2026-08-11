package kr.ai.tomas.common.currency;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.common.currency.CurrencyAmountFormatter.CurrencyStyle;
import lombok.extern.slf4j.Slf4j;

@Slf4j
class CurrencyAmountFormatterTest {
	/** 전치 통화 기호와 일반 금액의 음수 부호 위치를 검증합니다. */
	@Test
	void 통화_기호를_금액_앞에_표시한다() {
		/* given */
		final CurrencyStyle dollar = CurrencyStyle.prefix("$", "#,##0.00");
		log.info("Testing prefix currency formatting. symbol={}", dollar.symbol());

		/* when & then */
		assertThat(CurrencyAmountFormatter.format(new BigDecimal("1234.5"), dollar)).isEqualTo("$1,234.50");
		assertThat(CurrencyAmountFormatter.format(new BigDecimal("-1234.5"), dollar)).isEqualTo("-$1,234.50");
		assertThat(CurrencyAmountFormatter.format(BigDecimal.ZERO, dollar)).isEqualTo("$0.00");
	}

	/** 후치 통화 단위와 손익의 양수·음수·0 부호를 검증합니다. */
	@Test
	void 통화_단위를_금액_뒤에_표시하고_손익_부호를_적용한다() {
		/* given */
		final CurrencyStyle won = CurrencyStyle.suffix("원", "#,##0");
		log.info("Testing suffix currency change formatting. symbol={}", won.symbol());

		/* when & then */
		assertThat(CurrencyAmountFormatter.format(new BigDecimal("1234"), won)).isEqualTo("1,234 원");
		assertThat(CurrencyAmountFormatter.formatChange(new BigDecimal("1234"), won)).isEqualTo("+1,234 원");
		assertThat(CurrencyAmountFormatter.formatChange(new BigDecimal("-1234"), won)).isEqualTo("-1,234 원");
		assertThat(CurrencyAmountFormatter.formatChange(BigDecimal.ZERO, won)).isEqualTo("0 원");
	}

	/** 전치 통화 기호에서는 손익 부호가 기호보다 먼저 표시되는지 검증합니다. */
	@Test
	void 전치_통화의_손익_부호를_기호_앞에_표시한다() {
		/* given */
		final CurrencyStyle dollar = CurrencyStyle.prefix("$", "#,##0.##");

		/* when & then */
		assertThat(CurrencyAmountFormatter.formatChange(new BigDecimal("14.31"), dollar)).isEqualTo("+$14.31");
		assertThat(CurrencyAmountFormatter.formatChange(new BigDecimal("-14.31"), dollar)).isEqualTo("-$14.31");
		assertThat(CurrencyAmountFormatter.formatChange(BigDecimal.ZERO, dollar)).isEqualTo("$0");
	}

	/** 프로젝트에서 고정한 원화·달러 스타일을 통화 코드로 적용하는지 검증합니다. */
	@Test
	void 공통_통화_스타일을_통화_코드로_적용한다() {
		/* when & then */
		assertThat(CurrencyAmountFormatter.formatWon(new BigDecimal("1234.56"))).isEqualTo("1,235 원");
		assertThat(CurrencyAmountFormatter.formatDollar(new BigDecimal("1234.56"))).isEqualTo("$1,234.56");
		assertThat(CurrencyAmountFormatter.formatWonChange(new BigDecimal("1234.56"))).isEqualTo("+1,235 원");
		assertThat(CurrencyAmountFormatter.formatDollarChange(new BigDecimal("1234.56")))
			.isEqualTo("+$1,234.56");
		assertThat(CurrencyAmountFormatter.format(new BigDecimal("10"), Currency.KRW)).isEqualTo("10 원");
		assertThat(CurrencyAmountFormatter.formatChange(new BigDecimal("10"), Currency.USD)).isEqualTo("+$10");
	}

	/** 공통 소수점 패턴과 증감 부호 표시를 검증합니다. */
	@Test
	void 공통_숫자와_증감_부호를_표시한다() {
		/* when & then */
		assertThat(CurrencyAmountFormatter.formatNumber(new BigDecimal("1234.567"))).isEqualTo("1,234.57");
		assertThat(CurrencyAmountFormatter.formatSignedNumber(new BigDecimal("12.3"))).isEqualTo("+12.3");
		assertThat(CurrencyAmountFormatter.formatSignedNumber(new BigDecimal("-12.3"))).isEqualTo("-12.3");
		assertThat(CurrencyAmountFormatter.formatSignedNumber(BigDecimal.ZERO)).isEqualTo("0");
		assertThat(CurrencyAmountFormatter.formatQuantity(new BigDecimal("12.5"))).isEqualTo("12.5주");
		assertThat(CurrencyAmountFormatter.formatPercentage(new BigDecimal("12.3"))).isEqualTo("+12.3%");
	}
}
