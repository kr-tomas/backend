package kr.ai.tomas.common.currency;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Map;

import lombok.experimental.UtilityClass;

/** 통화 기호의 위치와 손익 부호 규칙을 일관된 형식으로 변환합니다. */
@UtilityClass
public class CurrencyAmountFormatter {
	private static final Map<Integer, String> CHANGE_SIGNS = Map.of(-1, "-", 0, "", 1, "+");
	private static final String DECIMAL_PATTERN = "#,##0.##";
	private static final CurrencyStyle KRW_STYLE = CurrencyStyle.suffix("원", "#,##0");
	private static final CurrencyStyle USD_STYLE = CurrencyStyle.prefix("$", DECIMAL_PATTERN);
	private static final Map<Currency, CurrencyStyle> CURRENCY_STYLES = Map.of(
		Currency.KRW, KRW_STYLE,
		Currency.USD, USD_STYLE);

	/** 프로젝트 공통 통화 스타일로 금액을 표시합니다. */
	public String format(final BigDecimal amount, final Currency currency) {
		return format(amount, CURRENCY_STYLES.get(currency));
	}

	/** 프로젝트 공통 통화 스타일로 손익 금액을 표시합니다. */
	public String formatChange(final BigDecimal amount, final Currency currency) {
		return formatChange(amount, CURRENCY_STYLES.get(currency));
	}

	/** 프로젝트 공통 숫자 형식으로 값을 표시합니다. */
	public String formatNumber(final BigDecimal number) {
		return formatNumber(number, DECIMAL_PATTERN);
	}

	/** 프로젝트 공통 숫자 형식으로 증감 부호와 값을 표시합니다. */
	public String formatSignedNumber(final BigDecimal number) {
		return CHANGE_SIGNS.get(number.signum()) + formatNumber(number.abs());
	}

	/** 원화 금액을 프로젝트 공통 형식으로 표시합니다. */
	public String formatWon(final BigDecimal amount) {
		return format(amount, Currency.KRW);
	}

	/** 원화 손익을 프로젝트 공통 형식으로 표시합니다. */
	public String formatWonChange(final BigDecimal amount) {
		return formatChange(amount, Currency.KRW);
	}

	/** 달러 금액을 프로젝트 공통 형식으로 표시합니다. */
	public String formatDollar(final BigDecimal amount) {
		return format(amount, Currency.USD);
	}

	/** 달러 손익을 프로젝트 공통 형식으로 표시합니다. */
	public String formatDollarChange(final BigDecimal amount) {
		return formatChange(amount, Currency.USD);
	}

	/** 주식 수량을 프로젝트 공통 형식으로 표시합니다. */
	public String formatQuantity(final BigDecimal quantity) {
		return formatNumber(quantity) + "주";
	}

	/** 수익률을 프로젝트 공통 형식으로 표시합니다. */
	public String formatPercentage(final BigDecimal rate) {
		return formatSignedNumber(rate) + '%';
	}

	/** 통화 금액을 표시합니다. 음수인 경우 통화 기호 앞에 음수 부호를 표시합니다. */
	public String format(final BigDecimal amount, final CurrencyStyle style) {
		return sign(amount, false) + styledAmount(amount.abs(), style);
	}

	/** 손익 금액을 표시합니다. 양수와 음수에 각각 부호를 표시하고 0에는 부호를 표시하지 않습니다. */
	public String formatChange(final BigDecimal amount, final CurrencyStyle style) {
		return sign(amount, true) + styledAmount(amount.abs(), style);
	}

	private String styledAmount(final BigDecimal amount, final CurrencyStyle style) {
		final String number = formatNumber(amount, style.numberPattern());
		if (style.position() == SymbolPosition.PREFIX) {
			return style.symbol() + number;
		}
		return number + ' ' + style.symbol();
	}

	private String sign(final BigDecimal amount, final boolean showPositiveSign) {
		if (amount.signum() > 0 && !showPositiveSign) {
			return "";
		}
		return CHANGE_SIGNS.get(amount.signum());
	}

	private String formatNumber(final BigDecimal number, final String pattern) {
		return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.US)).format(number);
	}

	/** 통화 기호가 표시될 위치입니다. */
	public enum SymbolPosition {
		PREFIX,
		SUFFIX
	}

	/** 통화 기호, 기호 위치, 숫자 형식을 함께 정의합니다. */
	public record CurrencyStyle(String symbol, SymbolPosition position, String numberPattern) {
		/** 숫자 앞에 통화 기호가 표시되는 형식을 생성합니다. */
		public static CurrencyStyle prefix(final String symbol, final String numberPattern) {
			return new CurrencyStyle(symbol, SymbolPosition.PREFIX, numberPattern);
		}

		/** 숫자 뒤에 공백과 통화 단위가 표시되는 형식을 생성합니다. */
		public static CurrencyStyle suffix(final String symbol, final String numberPattern) {
			return new CurrencyStyle(symbol, SymbolPosition.SUFFIX, numberPattern);
		}
	}
}
