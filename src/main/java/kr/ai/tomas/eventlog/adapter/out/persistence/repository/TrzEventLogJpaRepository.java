package kr.ai.tomas.eventlog.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.eventlog.adapter.out.persistence.entity.TrzEventLogEntity;
import kr.ai.tomas.eventlog.adapter.out.persistence.entity.TrzEventLogId;

public interface TrzEventLogJpaRepository extends JpaRepository<TrzEventLogEntity, TrzEventLogId> {
}
