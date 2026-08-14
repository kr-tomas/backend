package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

/** 크기, 여백과 정렬을 타입 안전한 체이닝 방식으로 구성하는 Markdown 이미지입니다. */
public final class MarkdownImage implements MarkdownElement {
	private final String alternativeText;
	private final String source;
	private ImageLength width;
	private ImageLength height;
	private ImageMargin margin;
	private ImagePadding padding;
	private ImageAlignment alignment;

	private MarkdownImage(final String alternativeText, final String source) {
		this.alternativeText = requireText(alternativeText);
		this.source = requireText(source);
	}

	public static MarkdownImage of(final String alternativeText, final String source) {
		return new MarkdownImage(alternativeText, source);
	}

	/** CommonMark 이미지 문법으로 변환합니다. 옵션 문자열은 이 클래스 내부에서만 생성합니다. */
	@Override
	public String toMarkdown() {
		final List<String> options = new ArrayList<>();
		addOption(options, new ImageOption("width", width == null ? null : width.value()));
		addOption(options, new ImageOption("height", height == null ? null : height.value()));
		addOption(options, new ImageOption("margin", margin == null ? null : margin.value()));
		addOption(options, new ImageOption("padding", padding == null ? null : padding.value()));
		addOption(options, new ImageOption("align", alignment == null ? null : alignment.value));
		final String title = options.isEmpty() ? "" : " \"" + String.join(";", options) + "\"";
		return "![" + alternativeText + "](" + source + title + ')';
	}

	private static void addOption(final List<String> options, final ImageOption option) {
		if (option.value() != null) {
			options.add(option.name() + '=' + option.value());
		}
	}

	private record ImageOption(String name, String value) {
	}

	private static String requireText(final String value) {
		if (hasInvalidText(value)) {
			throw new ReportingException(INVALID_MARKDOWN_IMAGE);
		}
		return value;
	}

	private static boolean hasInvalidText(final String value) {
		return value == null || value.isBlank() || value.contains("\"") || value.contains("\n");
	}

	public MarkdownImage width(final ImageLength width) {
		this.width = width;
		return this;
	}

	public MarkdownImage height(final ImageLength height) {
		this.height = height;
		return this;
	}

	public MarkdownImage margin(final ImageMargin margin) {
		this.margin = margin;
		return this;
	}

	public MarkdownImage padding(final ImagePadding padding) {
		this.padding = padding;
		return this;
	}

	public MarkdownImage alignment(final ImageAlignment alignment) {
		this.alignment = alignment;
		return this;
	}

	/** 이미지 높이와 상하 여백·패딩을 합산한 예상 블록 높이를 mm로 반환합니다. */
	public Optional<BigDecimal> estimatedHeightMillimeters() {
		final Optional<BigDecimal> imageHeight = height == null ? Optional.empty() : height.toMillimeters();
		if (imageHeight.isEmpty()) {
			return Optional.empty();
		}
		final Optional<BigDecimal> marginHeight = margin == null
			? Optional.of(BigDecimal.ZERO) : verticalLength(margin.values());
		final Optional<BigDecimal> paddingHeight = padding == null
			? Optional.of(BigDecimal.ZERO) : verticalLength(padding.values());
		if (marginHeight.isEmpty() || paddingHeight.isEmpty()) {
			return Optional.empty();
		}
		return Optional.of(imageHeight.orElseThrow()
			.add(marginHeight.orElseThrow())
			.add(paddingHeight.orElseThrow())
			.setScale(2, RoundingMode.HALF_UP));
	}

	private static Optional<BigDecimal> verticalLength(final List<ImageLength> values) {
		final ImageLength bottom = values.size() < 3 ? values.getFirst() : values.get(2);
		final List<ImageLength> vertical = List.of(values.getFirst(), bottom);
		BigDecimal total = BigDecimal.ZERO;
		for (final ImageLength length : vertical) {
			final Optional<BigDecimal> millimeters = length.toMillimeters();
			if (millimeters.isEmpty()) {
				return Optional.empty();
			}
			total = total.add(millimeters.orElseThrow());
		}
		return Optional.of(total);
	}

	public enum ImageAlignment {
		LEFT("left"), CENTER("center"), RIGHT("right");

		private final String value;

		ImageAlignment(final String value) {
			this.value = value;
		}
	}

	/** 호출부에서 CSS 문자열을 직접 입력하지 않도록 단위를 제한한 이미지 길이입니다. */
	public record ImageLength(String value) {
		public ImageLength {
			if (value == null || !value.matches("0|\\d+(?:\\.\\d+)?(?:px|%|mm|cm|in|pt)")) {
				throw new ReportingException(INVALID_MARKDOWN_IMAGE);
			}
		}

		public static ImageLength pixels(final int value) {
			return unit(value, "px");
		}

		public static ImageLength percent(final int value) {
			return unit(value, "%");
		}

		public static ImageLength millimeters(final int value) {
			return unit(value, "mm");
		}

		public static ImageLength zero() {
			return new ImageLength("0");
		}

		/** 절대 길이 단위를 mm로 변환하며 비율 단위는 계산하지 않습니다. */
		public Optional<BigDecimal> toMillimeters() {
			if ("0".equals(value)) {
				return Optional.of(BigDecimal.ZERO);
			}
			if (value.endsWith("%")) {
				return Optional.empty();
			}
			final String unit = value.replaceFirst("^[0-9.]+", "");
			final BigDecimal amount = new BigDecimal(value.substring(0, value.length() - unit.length()));
			final BigDecimal factor = Map.of(
				"px", new BigDecimal("0.2645833333"),
				"mm", BigDecimal.ONE,
				"cm", BigDecimal.TEN,
				"in", new BigDecimal("25.4"),
				"pt", new BigDecimal("0.3527777778")).get(unit);
			return Optional.of(amount.multiply(factor).setScale(4, RoundingMode.HALF_UP));
		}

		private static ImageLength unit(final int value, final String unit) {
			if (value < 0) {
				throw new ReportingException(INVALID_MARKDOWN_IMAGE);
			}
			return new ImageLength(value + unit);
		}
	}

	/** CSS margin의 1~4개 값을 타입 안전하게 구성합니다. */
	public record ImageMargin(List<ImageLength> values) {
		public ImageMargin {
			if (hasInvalidValues(values)) {
				throw new ReportingException(INVALID_MARKDOWN_IMAGE);
			}
			values = List.copyOf(values);
		}

		private static boolean hasInvalidValues(final List<ImageLength> values) {
			return values == null
				|| values.isEmpty()
				|| values.size() > 4
				|| values.stream().anyMatch(Objects::isNull);
		}

		public static ImageMargin all(final ImageLength value) {
			return new ImageMargin(List.of(value));
		}

		public static ImageMargin verticalHorizontal(
			final ImageLength vertical,
			final ImageLength horizontal
		) {
			return new ImageMargin(List.of(vertical, horizontal));
		}

		public String value() {
			return values.stream().map(ImageLength::value).reduce((left, right) -> left + ' ' + right).orElseThrow();
		}
	}

	/** CSS padding의 1~4개 값을 타입 안전하게 구성합니다. */
	public record ImagePadding(List<ImageLength> values) {
		public ImagePadding {
			if (hasInvalidValues(values)) {
				throw new ReportingException(INVALID_MARKDOWN_IMAGE);
			}
			values = List.copyOf(values);
		}

		private static boolean hasInvalidValues(final List<ImageLength> values) {
			return values == null
				|| values.isEmpty()
				|| values.size() > 4
				|| values.stream().anyMatch(Objects::isNull);
		}

		public static ImagePadding all(final ImageLength value) {
			return new ImagePadding(List.of(value));
		}

		public static ImagePadding verticalHorizontal(
			final ImageLength vertical,
			final ImageLength horizontal
		) {
			return new ImagePadding(List.of(vertical, horizontal));
		}

		public String value() {
			return values.stream().map(ImageLength::value).reduce((left, right) -> left + ' ' + right).orElseThrow();
		}
	}
}
