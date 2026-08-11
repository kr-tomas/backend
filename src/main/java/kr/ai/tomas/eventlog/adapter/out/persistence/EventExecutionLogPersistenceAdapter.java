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
import kr.ai.tomas.eventlog.adapter.out.persistence.repository.OrgEventLogJpaRepository;
import kr.ai.tomas.eventlog.adapter.out.persistence.repository.TrzEventLogLookupKey;
import kr.ai.tomas.eventlog.adapter.out.persistence.repository.TrzEventLogJpaRepository;
import kr.ai.tomas.eventlog.application.port.out.EventExecutionLogPort;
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

	@Override
	public void saveOriginal(final EventTrace trace) {
		final EventIdentifierParts originalParts = EventIdentifierParts.from(trace.orgEventId());
		findOrCreateOriginal(originalParts);
		orgEventLogRepository.flush();
	}

	@Override
	public void save(final EventExecutionLog log) {
		final EventIdentifierParts originalParts = EventIdentifierParts.from(new EventId(log.orgEventId()));
		final EventIdentifierParts transactionParts = EventIdentifierParts.from(new EventId(log.trzEventId()));
		final OrgEventLogId originalId = toOriginalId(originalParts);
		final OrgEventLogEntity original = orgEventLogRepository.findById(originalId)
			.orElseThrow(() -> new EventLogException(ORIGINAL_EVENT_LOG_NOT_FOUND));
		final TrzEventLogEntity transaction = toTransactionEntity(log, transactionParts);
		original.addTransaction(transaction);
		if (log.failure() != null) {
			transaction.attachError(ErrorTrzLogEntity.builder()
				.errorCode(log.failure().errorCode())
				.exceptionType(log.failure().exceptionType())
				.errorMessage(log.failure().errorMessage())
				.stackTrace(log.failure().stackTrace())
				.build());
		}
		orgEventLogRepository.flush();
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

	/** 실행 로그를 거래 이벤트 엔티티로 변환합니다. */
	private TrzEventLogEntity toTransactionEntity(
		final EventExecutionLog log,
		final EventIdentifierParts parts
	) {
		final String methodSequenceNumber = nextMethodSequenceNumber(parts);
		return TrzEventLogEntity.builder()
			.id(TrzEventLogId.builder()
				.transactionEventId(parts.id())
				.transactionDate(parts.transactionDate())
				.transactionTime(parts.transactionTime())
				.sequenceNumber(parts.sequenceNumber())
				.methodSequenceNumber(methodSequenceNumber)
				.build())
			.transactionServiceCode(parts.serviceCode())
			.serviceCode(log.serviceCode().getCode())
			.eventName(log.eventName())
			.methodSignature(log.methodSignature())
			.status(log.status())
			.startedAt(log.startedAt())
			.completedAt(log.completedAt())
			.elapsedMilliseconds(log.elapsedMilliseconds())
			.build();
	}

	/** 동일한 트랜잭션 안에서 메서드 호출 순번을 01부터 99까지 증가시킵니다. */
	private String nextMethodSequenceNumber(final EventIdentifierParts parts) {
		final int currentSequence = trzEventLogRepository.findMaxMethodSequenceNumber(
			new TrzEventLogLookupKey(
				parts.id(), parts.transactionDate(), parts.transactionTime(), parts.sequenceNumber()))
			.map(Integer::parseInt)
			.orElse(0);
		final int nextSequence = currentSequence + 1;
		if (nextSequence > MAX_METHOD_SEQUENCE) {
			throw new EventLogException(METHOD_SEQUENCE_EXCEEDED);
		}
		return "%02d".formatted(nextSequence);
	}
}
