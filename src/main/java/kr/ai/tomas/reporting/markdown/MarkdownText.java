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

	public MarkdownText italic(final Object value) {
		final String content = escape(requireText(value)).replace("*", "\\*");
		fragments.add(() -> "*" + content + "*");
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
			if (!uri.isAbsolute() || !URL_SCHEMES.contains(uri.getScheme().toLowerCase()) || uri.getHost() == null) {
				throw new ReportingException(INVALID_MARKDOWN_LINK);
			}
			return uri.toASCIIString().replace("(", "%28").replace(")", "%29");
		} catch (final URISyntaxException | NullPointerException exception) {
			throw new ReportingException(INVALID_MARKDOWN_LINK, exception);
		}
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
