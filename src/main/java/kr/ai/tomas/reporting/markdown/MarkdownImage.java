package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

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
		if (value == null || value.isBlank() || value.contains("\"") || value.contains("\n")) {
			throw new ReportingException(INVALID_MARKDOWN_IMAGE);
		}
		return value;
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
			if (values == null || values.isEmpty() || values.size() > 4
				|| values.stream().anyMatch(Objects::isNull)) {
				throw new ReportingException(INVALID_MARKDOWN_IMAGE);
			}
			values = List.copyOf(values);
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
			if (values == null || values.isEmpty() || values.size() > 4
				|| values.stream().anyMatch(Objects::isNull)) {
				throw new ReportingException(INVALID_MARKDOWN_IMAGE);
			}
			values = List.copyOf(values);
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
