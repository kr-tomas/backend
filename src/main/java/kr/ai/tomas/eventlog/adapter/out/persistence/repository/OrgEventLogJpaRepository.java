package kr.ai.tomas.eventlog.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.eventlog.adapter.out.persistence.entity.OrgEventLogEntity;
import kr.ai.tomas.eventlog.adapter.out.persistence.entity.OrgEventLogId;

public interface OrgEventLogJpaRepository extends JpaRepository<OrgEventLogEntity, OrgEventLogId> {
}
