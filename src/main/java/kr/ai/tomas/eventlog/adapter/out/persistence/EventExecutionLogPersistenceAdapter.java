package kr.ai.tomas.eventlog.adapter.out.persistence;

import static kr.ai.tomas.eventlog.domain.exception.EventLogErrorCode.*;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.event.EventId;
import kr.ai.tomas.common.event.EventTrace;
import kr.ai.tomas.eventlog.adapter.out.persistence.entity.ErrorTrzLogEntity;
import kr.ai.tomas.eventlog.adapter.out.persistence.entity.OrgEventLogEntity;
import kr.ai.tomas.eventlog.adapter.out.persistence.entity.OrgEventLogId;
import kr.ai.tomas.eventlog.adapter.out.persistence.entity.TrzEventLogEntity;
import kr.ai.tomas.eventlog.adapter.out.persistence.entity.TrzEventLogId;
import kr.ai.tomas.eventlog.adapter.out.persistence.entity.TrzMethodLogEntity;
import kr.ai.tomas.eventlog.adapter.out.persistence.entity.TrzMethodLogId;
import kr.ai.tomas.eventlog.adapter.out.persistence.repository.OrgEventLogJpaRepository;
import kr.ai.tomas.eventlog.adapter.out.persistence.repository.ErrorTrzLogJpaRepository;
import kr.ai.tomas.eventlog.adapter.out.persistence.repository.TrzEventLogJpaRepository;
import kr.ai.tomas.eventlog.application.port.out.EventExecutionLogPort;
import kr.ai.tomas.eventlog.application.command.PrepareEventTransactionCommand;
import kr.ai.tomas.eventlog.domain.EventExecutionLog;
import kr.ai.tomas.eventlog.domain.EventIdentifierParts;
import kr.ai.tomas.eventlog.domain.exception.EventLogException;
import lombok.RequiredArgsConstructor;

@Adapter(type = AdapterType.OUT)
@RequiredArgsConstructor
public class EventExecutionLogPersistenceAdapter implements EventExecutionLogPort {
	private static final int MAX_METHOD_SEQUENCE = 99;

	private final OrgEventLogJpaRepository orgEventLogRepository;
	private final TrzEventLogJpaRepository trzEventLogRepository;
	private final ErrorTrzLogJpaRepository errorTrzLogRepository;

	@Override
	public void saveOriginal(final EventTrace trace) {
		final EventIdentifierParts originalParts = EventIdentifierParts.from(trace.orgEventId());
		findOrCreateOriginal(originalParts);
		orgEventLogRepository.flush();
	}

	@Override
	public void saveTransaction(final PrepareEventTransactionCommand command) {
		final EventIdentifierParts originalParts = EventIdentifierParts.from(command.trace().orgEventId());
		final EventIdentifierParts transactionParts = EventIdentifierParts.from(command.trace().trzEventId());
		final OrgEventLogEntity original = orgEventLogRepository.findById(toOriginalId(originalParts))
			.orElseThrow(() -> new EventLogException(ORIGINAL_EVENT_LOG_NOT_FOUND));
		final TrzEventLogId transactionId = toTransactionId(transactionParts);
		if (!trzEventLogRepository.existsById(transactionId)) {
			original.addTransaction(TrzEventLogEntity.builder()
				.id(transactionId)
				.transactionServiceCode(transactionParts.serviceCode())
				.serviceCode(command.serviceCode().getCode())
				.eventName(command.eventName())
				.startedAt(command.startedAt())
				.build());
		}
		orgEventLogRepository.flush();
	}

	@Override
	public void save(final EventExecutionLog log) {
		final EventIdentifierParts originalParts = EventIdentifierParts.from(new EventId(log.orgEventId()));
		final EventIdentifierParts transactionParts = EventIdentifierParts.from(new EventId(log.trzEventId()));
		final OrgEventLogId originalId = toOriginalId(originalParts);
		final OrgEventLogEntity original = orgEventLogRepository.findById(originalId)
			.orElseThrow(() -> new EventLogException(ORIGINAL_EVENT_LOG_NOT_FOUND));
		final TrzEventLogId transactionId = toTransactionId(transactionParts);
		final TrzEventLogEntity transaction = trzEventLogRepository.findById(transactionId)
			.orElseGet(() -> createTransaction(log, transactionParts, original, transactionId));
		final TrzMethodLogEntity method = toMethodEntity(log, transactionParts);
		transaction.addMethod(method);
		if (log.failure() != null && !hasRecordedError(transactionParts)) {
			method.attachError(ErrorTrzLogEntity.builder()
				.errorCode(log.failure().errorCode())
				.exceptionType(log.failure().exceptionType())
				.errorMessage(log.failure().errorMessage())
				.stackTrace(log.failure().stackTrace())
				.build());
		}
		orgEventLogRepository.flush();
	}

	/** 거래 UUID와 최초 거래 일시가 같은 오류 상세가 이미 저장되었는지 확인합니다. */
	private boolean hasRecordedError(final EventIdentifierParts parts) {
		return errorTrzLogRepository.existsByIdTransactionEventIdAndIdTransactionDateAndIdTransactionTime(
			parts.id(), parts.transactionDate(), parts.transactionTime());
	}

	/** 원거래 로그를 조회하고 없으면 생성합니다. */
	private OrgEventLogEntity findOrCreateOriginal(final EventIdentifierParts parts) {
		final OrgEventLogId id = toOriginalId(parts);
		return orgEventLogRepository.findById(id)
			.orElseGet(() -> orgEventLogRepository.save(toOriginalEntity(id, parts)));
	}

	/** 분리된 원본 EventId를 원본 이벤트 엔티티로 변환합니다. */
	private OrgEventLogEntity toOriginalEntity(
		final OrgEventLogId id,
		final EventIdentifierParts parts
	) {
		return OrgEventLogEntity.builder()
			.id(id)
			.serviceCode(parts.serviceCode())
			.sequenceNumber(parts.sequenceNumber())
			.build();
	}

	/** EventId 분해 결과를 원본 이벤트 복합키로 변환합니다. */
	private OrgEventLogId toOriginalId(final EventIdentifierParts parts) {
		return OrgEventLogId.builder()
			.orgEventId(parts.id())
			.transactionDate(parts.transactionDate())
			.transactionTime(parts.transactionTime())
			.build();
	}

	/** 최초 메서드 실행에서 거래 이벤트를 생성합니다. */
	private TrzEventLogEntity createTransaction(
		final EventExecutionLog log,
		final EventIdentifierParts parts,
		final OrgEventLogEntity original,
		final TrzEventLogId id
	) {
		final TrzEventLogEntity transaction = TrzEventLogEntity.builder()
			.id(id)
			.transactionServiceCode(parts.serviceCode())
			.serviceCode(log.serviceCode().getCode())
			.eventName(log.eventName())
			.startedAt(log.startedAt())
			.build();
		original.addTransaction(transaction);
		return transaction;
	}

	private TrzEventLogId toTransactionId(final EventIdentifierParts parts) {
		return TrzEventLogId.builder()
				.transactionEventId(parts.id())
				.transactionDate(parts.transactionDate())
				.transactionTime(parts.transactionTime())
				.sequenceNumber(parts.sequenceNumber())
				.build();
	}

	/** 실행 로그를 거래 이벤트 하위의 메서드 실행 엔티티로 변환합니다. */
	private TrzMethodLogEntity toMethodEntity(final EventExecutionLog log, final EventIdentifierParts parts) {
		validateMethodSequence(log.methodSequenceNumber());
		return TrzMethodLogEntity.builder()
			.id(TrzMethodLogId.builder()
				.transactionEventId(parts.id())
				.transactionDate(parts.transactionDate())
				.transactionTime(parts.transactionTime())
				.sequenceNumber(parts.sequenceNumber())
				.methodSequenceNumber(log.methodSequenceNumber())
				.build())
			.serviceCode(log.serviceCode().getCode())
			.methodSignature(log.methodSignature())
			.spanId(log.spanId())
			.parentSpanId(log.parentSpanId())
			.retryAttempt(log.retryAttempt())
			.status(log.status())
			.startedAt(log.startedAt())
			.completedAt(log.completedAt())
			.elapsedMilliseconds(log.elapsedMilliseconds())
			.build();
	}

	private void validateMethodSequence(final String methodSequenceNumber) {
		final int sequence = Integer.parseInt(methodSequenceNumber);
		if (sequence < 1 || sequence > MAX_METHOD_SEQUENCE) {
			throw new EventLogException(METHOD_SEQUENCE_EXCEEDED);
		}
	}
}
