package kr.ai.tomas.common.shell;

import java.io.IOException;
import java.util.Arrays;
import java.util.Objects;
import java.util.stream.Stream;

import org.jline.reader.EndOfFileException;
import org.jline.reader.UserInterruptException;
import org.jline.terminal.Terminal;
import org.springframework.dao.DataAccessException;
import org.springframework.web.client.RestClientException;

import kr.ai.tomas.common.exception.GlobalErrorCode;
import kr.ai.tomas.common.exception.GlobalException;
import kr.ai.tomas.common.exception.GlobalSystemErrorCode;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * Shell 명령 실패를 오류 코드, 사용자 메시지, 다음 조치 명령으로 구성된 공통 패널로 출력합니다.
 * 예외가 스스로 가진 메시지는 출력하지 않고 미리 정의된 메시지만 사용해 민감정보와 스택 트레이스 노출을 막습니다.
 */
@RequiredArgsConstructor
public class ShellErrorPresenter {
	private static final String TITLE = "실행 실패";
	private static final int MAX_CAUSE_DEPTH = 10;

	private final Terminal terminal;

	/**
	 * 실패한 명령과 예외를 사용자가 이해할 수 있는 패널 문자열로 만듭니다.
	 *
	 * @param commandName 실패한 Shell 명령 이름
	 * @param throwable 실패 원인 예외
	 * @return 오류 코드와 조치 안내를 담은 패널 문자열
	 */
	public String print(final String commandName, final Throwable throwable) {
		final Throwable cause = classifiable(throwable);
		final ShellErrorKind kind = ShellErrorKind.of(cause);
		return ShellPanel.titled(TITLE)
			.row("명령", commandName)
			.row("오류 코드", code(cause, kind))
			.row("원인", message(cause, kind))
			.row("조치", kind.getGuide().formatted(commandName))
			.render(terminal);
	}

	/**
	 * 원인 체인에서 분류 가능한 첫 예외를 찾습니다.
	 *
	 * @param throwable 최초로 전달받은 예외
	 * @return 분류 가능한 예외. 없으면 전달받은 예외 그대로
	 */
	private Throwable classifiable(final Throwable throwable) {
		return Stream.iterate(throwable, Objects::nonNull, Throwable::getCause)
			.limit(MAX_CAUSE_DEPTH)
			.filter(candidate -> ShellErrorKind.of(candidate) != ShellErrorKind.UNEXPECTED)
			.findFirst()
			.orElse(throwable);
	}

	/**
	 * 출력할 오류 코드를 결정합니다. 프로젝트 예외는 자신의 코드를, 그 외에는 분류별 코드를 사용합니다.
	 *
	 * @param cause 분류된 예외
	 * @param kind 예외 분류
	 * @return 출력할 오류 코드
	 */
	private String code(final Throwable cause, final ShellErrorKind kind) {
		return cause instanceof GlobalException exception ? exception.getCode() : kind.getErrorCode().getCode();
	}

	/**
	 * 출력할 사용자 메시지를 결정합니다. 프로젝트 예외만 자신의 메시지를 사용합니다.
	 *
	 * @param cause 분류된 예외
	 * @param kind 예외 분류
	 * @return 출력할 사용자 메시지
	 */
	private String message(final Throwable cause, final ShellErrorKind kind) {
		return cause instanceof GlobalException exception ? exception.getMessage() : kind.getErrorCode().getMessage();
	}

	/** 예외 종류별 오류 코드와 다음 조치 안내를 정의합니다. 선언 순서가 곧 판별 순서입니다. */
	@Getter
	@AllArgsConstructor
	enum ShellErrorKind {
		INPUT_CANCELLED(UserInterruptException.class, ShellErrorCode.INPUT_CANCELLED,
			"다시 실행: `%s`"),
		INPUT_CLOSED(EndOfFileException.class, ShellErrorCode.INPUT_CLOSED,
			"다시 실행: `%s`"),
		DOMAIN(GlobalException.class, GlobalSystemErrorCode.UNEXPECTED_ERROR,
			"`status`로 설정을 확인한 뒤 다시 실행: `%s`"),
		EXTERNAL_API(RestClientException.class, ShellErrorCode.EXTERNAL_API_FAILED,
			"잠시 후 다시 실행: `%s`"),
		EXTERNAL_IO(IOException.class, ShellErrorCode.EXTERNAL_API_FAILED,
			"잠시 후 다시 실행: `%s`"),
		DATABASE(DataAccessException.class, ShellErrorCode.DATABASE_FAILED,
			"잠시 후 다시 실행: `%s`"),
		INVALID_INPUT(IllegalArgumentException.class, ShellErrorCode.INVALID_INPUT,
			"입력 값을 확인한 뒤 다시 실행: `%s`"),
		UNEXPECTED(Throwable.class, GlobalSystemErrorCode.UNEXPECTED_ERROR,
			"다시 실행: `%s`. 상세 원인은 DEBUG 로그에서 확인합니다.");

		private final Class<? extends Throwable> type;
		private final GlobalErrorCode errorCode;
		private final String guide;

		/**
		 * 예외 타입에 해당하는 분류를 찾습니다.
		 *
		 * @param throwable 분류할 예외
		 * @return 일치하는 분류. 없으면 {@code UNEXPECTED}
		 */
		static ShellErrorKind of(final Throwable throwable) {
			return Arrays.stream(values())
				.filter(kind -> kind != UNEXPECTED && kind.type.isInstance(throwable))
				.findFirst()
				.orElse(UNEXPECTED);
		}
	}
}
