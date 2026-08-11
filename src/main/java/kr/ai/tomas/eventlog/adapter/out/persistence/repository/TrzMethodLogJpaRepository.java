package kr.ai.tomas.eventlog.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.eventlog.adapter.out.persistence.entity.TrzMethodLogEntity;
import kr.ai.tomas.eventlog.adapter.out.persistence.entity.TrzMethodLogId;

public interface TrzMethodLogJpaRepository extends JpaRepository<TrzMethodLogEntity, TrzMethodLogId> {
}
