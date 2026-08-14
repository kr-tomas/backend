package kr.ai.tomas.reporting.markdown;

import static kr.ai.tomas.reporting.domain.exception.ReportingErrorCode.*;

import java.net.URI;
import java.net.URISyntaxException;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import kr.ai.tomas.reporting.domain.exception.ReportingException;

/** 일반 텍스트, 강조와 URL 링크를 순서대로 조합하는 인라인 Markdown 객체입니다. */
public final class MarkdownText implements MarkdownInline {
	private static final Set<String> URL_SCHEMES = Set.of("http", "https");
	private final List<MarkdownInline> fragments = new ArrayList<>();

	public static MarkdownText create() {
		return new MarkdownText();
	}

	public static MarkdownText plain(final Object value) {
		return create().text(value);
	}

	public MarkdownText text(final Object value) {
		final String content = escape(requireText(value));
		fragments.add(() -> content);
		return this;
	}

	public MarkdownText bold(final Object value) {
		final String content = escape(requireText(value)).replace("**", "\\*\\*");
		fragments.add(() -> "**" + content + "**");
		return this;
	}

	/** 색상이나 링크가 적용된 인라인 객체 전체를 굵게 강조합니다. */
	public MarkdownText bold(final MarkdownInline inline) {
		if (inline == null) {
			throw new ReportingException(INVALID_MARKDOWN_INLINE);
		}
		fragments.add(() -> "**" + inline.toMarkdown() + "**");
		return this;
	}

	public MarkdownText italic(final Object value) {
		final String content = escape(requireText(value)).replace("*", "\\*");
		fragments.add(() -> "*" + content + "*");
		return this;
	}

	/** 이미 검증된 다른 인라인 객체를 현재 문자 조합에 이어 붙입니다. */
	public MarkdownText append(final MarkdownInline inline) {
		if (inline == null) {
			throw new ReportingException(INVALID_MARKDOWN_INLINE);
		}
		fragments.add(inline);
		return this;
	}

	/** 지정한 색상을 일반 문자에 적용합니다. */
	public MarkdownText color(final Object value, final MarkdownTextColor color) {
		if (color == null) {
			throw new ReportingException(INVALID_MARKDOWN_INLINE);
		}
		final String content = escape(requireText(value));
		fragments.add(() -> '[' + content + "](" + color.destination() + ')');
		return this;
	}

	/** 지정한 색상과 굵은 강조를 문자에 함께 적용합니다. */
	public MarkdownText boldColor(final Object value, final MarkdownTextColor color) {
		if (color == null) {
			throw new ReportingException(INVALID_MARKDOWN_INLINE);
		}
		final String content = escape(requireText(value)).replace("**", "\\*\\*");
		fragments.add(() -> "[**" + content + "**](" + color.destination() + ')');
		return this;
	}

	public MarkdownText link(final Object label, final String url) {
		final String linkLabel = escape(requireText(label));
		final String target = requireUrl(url);
		fragments.add(() -> '[' + linkLabel + "](" + target + ')');
		return this;
	}

	@Override
	public String toMarkdown() {
		if (fragments.isEmpty()) {
			throw new ReportingException(INVALID_MARKDOWN_INLINE);
		}
		return fragments.stream().map(MarkdownInline::toMarkdown)
			.reduce((left, right) -> left + right).orElseThrow();
	}

	private static String requireText(final Object value) {
		if (value == null || String.valueOf(value).isBlank()) {
			throw new ReportingException(INVALID_MARKDOWN_INLINE);
		}
		return String.valueOf(value);
	}

	private static String requireUrl(final String url) {
		try {
			final URI uri = new URI(url);
			if (hasInvalidUrl(uri)) {
				throw new ReportingException(INVALID_MARKDOWN_LINK);
			}
			return uri.toASCIIString().replace("(", "%28").replace(")", "%29");
		} catch (final URISyntaxException | NullPointerException exception) {
			throw new ReportingException(INVALID_MARKDOWN_LINK, exception);
		}
	}

	private static boolean hasInvalidUrl(final URI uri) {
		return !uri.isAbsolute()
			|| !URL_SCHEMES.contains(uri.getScheme().toLowerCase())
			|| uri.getHost() == null;
	}

	private static String escape(final String value) {
		return value.replace("\\", "\\\\")
			.replace("`", "\\`")
			.replace("[", "\\[")
			.replace("]", "\\]")
			.replace("<", "\\<")
			.replace(">", "\\>");
	}
}
