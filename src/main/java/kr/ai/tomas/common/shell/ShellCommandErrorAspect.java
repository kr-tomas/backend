package kr.ai.tomas.common.shell;

import java.lang.reflect.Method;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.aspectj.lang.reflect.MethodSignature;
import org.springframework.aop.support.AopUtils;
import org.springframework.core.Ordered;
import org.springframework.core.annotation.AnnotatedElementUtils;
import org.springframework.core.annotation.Order;
import org.springframework.shell.core.command.annotation.Command;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/**
 * 모든 Shell 명령의 공통 실패 처리 지점입니다.
 * 명령별 try/catch 없이 예외를 한 곳에서 잡아 사용자 안내로 바꾸고 원인 예외는 DEBUG 로그로만 남깁니다.
 */
@Slf4j
@Aspect
@Order(Ordered.HIGHEST_PRECEDENCE)
@RequiredArgsConstructor
public class ShellCommandErrorAspect {
	private final ShellErrorPresenter errorPresenter;

	/**
	 * Shell 명령 실행을 감싸 예외를 사용자 안내 문자열로 변환합니다.
	 *
	 * @param joinPoint 실행 중인 Shell 명령
	 * @return 명령 실행 결과. 실패하면 오류 안내 문자열
	 * @throws Throwable 복구할 수 없는 오류
	 */
	@Around("@annotation(org.springframework.shell.core.command.annotation.Command)")
	public Object handleFailure(final ProceedingJoinPoint joinPoint) throws Throwable {
		final String commandName = commandName(joinPoint);
		try {
			return joinPoint.proceed();
		} catch (final Exception exception) {
			log.debug("Shell 명령 실행에 실패했습니다. command={}", commandName, exception);
			return errorPresenter.print(commandName, exception);
		}
	}

	/**
	 * 실행 중인 명령의 사용자 노출 이름을 구합니다.
	 *
	 * @param joinPoint 실행 중인 Shell 명령
	 * @return {@code @Command}에 선언한 이름. 없으면 함수 이름
	 */
	private String commandName(final ProceedingJoinPoint joinPoint) {
		final Method method = AopUtils.getMostSpecificMethod(((MethodSignature)joinPoint.getSignature()).getMethod(),
			AopUtils.getTargetClass(joinPoint.getTarget()));
		final Command command = AnnotatedElementUtils.findMergedAnnotation(method, Command.class);
		final String name = command == null ? "" : String.join(" ", command.name());
		return name.isBlank() ? method.getName() : name;
	}
}
