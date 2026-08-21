package kr.ai.tomas.notification.adapter.in.aop;

import static kr.ai.tomas.common.exception.GlobalSystemErrorCode.*;

import java.time.Clock;
import java.time.Instant;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.annotation.Around;
import org.aspectj.lang.annotation.Aspect;
import org.springframework.core.annotation.Order;
import org.springframework.stereotype.Component;

import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.common.event.EventTraceContext;
import kr.ai.tomas.common.exception.GlobalException;
import kr.ai.tomas.notification.application.command.RecordEmailDeliveryCommand;
import kr.ai.tomas.notification.application.command.SendEmailCommand;
import kr.ai.tomas.notification.application.port.in.RecordEmailDeliveryUseCase;
import kr.ai.tomas.notification.domain.email.EmailDeliveryResult;
import kr.ai.tomas.notification.domain.email.EmailDeliveryStatus;
import kr.ai.tomas.notification.domain.email.MaskedEmailAddress;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

/** 이메일 발송 메서드의 성공과 실패를 NOTI 스키마에 기록합니다. */
@Slf4j
@Aspect
@Order(2)
@Component
@RequiredArgsConstructor
public class EmailDeliveryHistoryAspect {
	private final RecordEmailDeliveryUseCase recordEmailDeliveryUseCase;
	private final EventTraceContext eventTraceContext;
	private final Clock clock;

	/** 이메일 발송 결과를 기록하고 원래 반환값 또는 예외를 그대로 전달합니다. */
	@Around("@annotation(kr.ai.tomas.notification.adapter.in.aop.EmailDeliveryTracked)")
	public Object historyRecord(final ProceedingJoinPoint joinPoint) throws Throwable {
		final SendEmailCommand sendCommand = (SendEmailCommand)joinPoint.getArgs()[0];
		final EventTrace trace = eventTraceContext.current();
		final MaskedEmailAddress recipient = MaskedEmailAddress.from(
			sendCommand.message().recipients().getFirst());
		recordSafely(preparingCommand(trace, recipient));
		try {
			final EmailDeliveryResult result = (EmailDeliveryResult)joinPoint.proceed();
			recordSafely(RecordEmailDeliveryCommand.builder()
				.originalEventId(trace.orgEventId().objectId())
				.transactionDate(trace.orgEventId().transactionDate())
				.transactionTime(trace.orgEventId().transactionTime())
				.recipient(recipient)
				.status(EmailDeliveryStatus.SUCCESS)
				.completedAt(result.sentAt())
				.build());
			return result;
		} catch (final Throwable throwable) {
			recordSafely(RecordEmailDeliveryCommand.builder()
				.originalEventId(trace.orgEventId().objectId())
				.transactionDate(trace.orgEventId().transactionDate())
				.transactionTime(trace.orgEventId().transactionTime())
				.recipient(recipient)
				.status(EmailDeliveryStatus.FAILED)
				.errorCode(errorCode(throwable))
				.completedAt(Instant.now(clock))
				.build());
			throw throwable;
		}
	}

	/** 대상 이메일 발송 전 저장할 준비 중 이력을 생성합니다. */
	private RecordEmailDeliveryCommand preparingCommand(
		final EventTrace trace,
		final MaskedEmailAddress recipient
	) {
		return RecordEmailDeliveryCommand.builder()
			.originalEventId(trace.orgEventId().objectId())
			.transactionDate(trace.orgEventId().transactionDate())
			.transactionTime(trace.orgEventId().transactionTime())
			.recipient(recipient)
			.status(EmailDeliveryStatus.PREPARING)
			.build();
	}

	/** 발송 이력 저장 장애가 실제 이메일 발송 결과를 변경하지 않도록 격리합니다. */
	private void recordSafely(final RecordEmailDeliveryCommand command) {
		try {
			recordEmailDeliveryUseCase.record(command);
		} catch (final RuntimeException storageException) {
			log.error("Email delivery history storage failed. orgEventId={}, status={}",
				command.originalEventId(), command.status(), storageException);
		}
	}

	/** 원인 예외 체인에서 프로젝트 9자리 오류 코드를 찾습니다. */
	private String errorCode(final Throwable throwable) {
		Throwable current = throwable;
		while (current != null) {
			if (current instanceof GlobalException globalException) {
				return globalException.getCode();
			}
			current = current.getCause();
		}
		return UNEXPECTED_ERROR.getCode();
	}
}
