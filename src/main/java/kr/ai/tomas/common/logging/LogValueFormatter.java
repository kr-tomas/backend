package kr.ai.tomas.common.logging;

import java.lang.reflect.Array;
import java.lang.reflect.RecordComponent;
import java.time.temporal.TemporalAccessor;
import java.util.Collection;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;

/** 함수 호출 로그에 사용할 값을 크기 제한과 민감정보 마스킹 규칙에 따라 변환합니다. */
public class LogValueFormatter {
	private static final String MASKED = "[MASKED]";
	private static final int MAX_VALUE_LENGTH = 500;
	private static final int MAX_COLLECTION_SIZE = 10;
	private static final int MAX_DEPTH = 3;
	private static final String[] SENSITIVE_NAMES = {
		"password", "passwd", "secret", "token", "authorization", "credential", "apikey", "clientid",
		"accountnumber", "accountno", "accountid"
	};

	public String formatArguments(final String[] parameterNames, final Object[] arguments) {
		try {
			return formatArgumentsSafely(parameterNames, arguments);
		} catch (final RuntimeException exception) {
			return "[UNAVAILABLE]";
		}
	}

	private String formatArgumentsSafely(final String[] parameterNames, final Object[] arguments) {
		if (arguments == null || arguments.length == 0) {
			return "[]";
		}
		final StringBuilder formatted = new StringBuilder("[");
		for (int index = 0; index < arguments.length; index++) {
			if (index > 0) {
				formatted.append(", ");
			}
			final String name = parameterName(parameterNames, index);
			formatted.append(name).append('=').append(formatNamedValue(new NamedValue(name, arguments[index], 0)));
		}
		return limit(formatted.append(']').toString());
	}

	public String format(final Object value) {
		try {
			return limit(formatValue(value, 0));
		} catch (final RuntimeException exception) {
			return "[UNAVAILABLE]";
		}
	}

	public String formatThrowable(final Throwable throwable) {
		try {
			final Throwable cause = unwrap(throwable);
			return cause.getClass().getSimpleName() + "(message=" + limit(String.valueOf(cause.getMessage())) + ")";
		} catch (final RuntimeException exception) {
			return throwable.getClass().getSimpleName();
		}
	}

	private String formatNamedValue(final NamedValue namedValue) {
		return isSensitive(namedValue.name()) ? MASKED : formatValue(namedValue.value(), namedValue.depth());
	}

	private String formatValue(final Object value, final int depth) {
		if (value == null) {
			return "null";
		}
		if (depth >= MAX_DEPTH) {
			return '<' + value.getClass().getSimpleName() + '>';
		}
		if (value instanceof CharSequence text) {
			return '"' + limit(text.toString()) + '"';
		}
		if (isSimpleValue(value)) {
			return limit(String.valueOf(value));
		}
		if (value.getClass().isArray()) {
			return formatArray(value, depth);
		}
		if (value instanceof Collection<?> collection) {
			return formatIterable(new IterableValue(collection.iterator(), collection.size(), depth));
		}
		if (value instanceof Map<?, ?> map) {
			return formatMap(map, depth);
		}
		if (value.getClass().isRecord()) {
			return formatRecord(value, depth);
		}
		return '<' + value.getClass().getSimpleName() + '>';
	}

	private boolean isSimpleValue(final Object value) {
		return value instanceof Number || value instanceof Boolean || value instanceof Character
			|| value instanceof Enum<?> || value instanceof TemporalAccessor || value instanceof UUID;
	}

	private String formatArray(final Object array, final int depth) {
		final int size = Array.getLength(array);
		final StringBuilder formatted = new StringBuilder("[");
		final int displayedSize = Math.min(size, MAX_COLLECTION_SIZE);
		for (int index = 0; index < displayedSize; index++) {
			appendSeparator(formatted, index);
			formatted.append(formatValue(Array.get(array, index), depth + 1));
		}
		return finishContainer(new ContainerState(formatted, size, displayedSize, ']'));
	}

	private String formatIterable(final IterableValue iterable) {
		final StringBuilder formatted = new StringBuilder("[");
		int index = 0;
		while (iterable.iterator().hasNext() && index < MAX_COLLECTION_SIZE) {
			appendSeparator(formatted, index);
			formatted.append(formatValue(iterable.iterator().next(), iterable.depth() + 1));
			index++;
		}
		return finishContainer(new ContainerState(formatted, iterable.size(), index, ']'));
	}

	private String formatMap(final Map<?, ?> map, final int depth) {
		final StringBuilder formatted = new StringBuilder("{");
		int index = 0;
		for (final Map.Entry<?, ?> entry : map.entrySet()) {
			if (index >= MAX_COLLECTION_SIZE) {
				break;
			}
			appendSeparator(formatted, index);
			final String key = String.valueOf(entry.getKey());
			formatted.append(key).append('=').append(
				formatNamedValue(new NamedValue(key, entry.getValue(), depth + 1)));
			index++;
		}
		return finishContainer(new ContainerState(formatted, map.size(), index, '}'));
	}

	private String formatRecord(final Object record, final int depth) {
		final StringBuilder formatted = new StringBuilder(record.getClass().getSimpleName()).append('(');
		final RecordComponent[] components = record.getClass().getRecordComponents();
		for (int index = 0; index < components.length; index++) {
			appendSeparator(formatted, index);
			final RecordComponent component = components[index];
			formatted.append(component.getName()).append('=');
			try {
				final Object value = component.getAccessor().invoke(record);
				formatted.append(formatNamedValue(new NamedValue(component.getName(), value, depth + 1)));
			} catch (final ReflectiveOperationException exception) {
				formatted.append("[UNAVAILABLE]");
			}
		}
		return formatted.append(')').toString();
	}

	private void appendSeparator(final StringBuilder formatted, final int index) {
		if (index > 0) {
			formatted.append(", ");
		}
	}

	private String finishContainer(final ContainerState state) {
		if (state.size() > state.displayedSize()) {
			state.formatted().append(", ...(").append(state.size() - state.displayedSize()).append(" more)");
		}
		return state.formatted().append(state.closingCharacter()).toString();
	}

	private String parameterName(final String[] parameterNames, final int index) {
		return parameterNames != null && index < parameterNames.length && parameterNames[index] != null
			? parameterNames[index]
			: "arg" + index;
	}

	private boolean isSensitive(final String name) {
		final String normalizedName = name.replace("_", "").replace("-", "").toLowerCase();
		for (final String sensitiveName : SENSITIVE_NAMES) {
			if (normalizedName.contains(sensitiveName)) {
				return true;
			}
		}
		return false;
	}

	private Throwable unwrap(final Throwable throwable) {
		return throwable.getCause() == null ? throwable : throwable.getCause();
	}

	private String limit(final String value) {
		return value.length() <= MAX_VALUE_LENGTH ? value : value.substring(0, MAX_VALUE_LENGTH) + "...(truncated)";
	}

	private record NamedValue(String name, Object value, int depth) {
	}

	private record IterableValue(Iterator<?> iterator, int size, int depth) {
	}

	private record ContainerState(StringBuilder formatted, int size, int displayedSize, char closingCharacter) {
	}
}
