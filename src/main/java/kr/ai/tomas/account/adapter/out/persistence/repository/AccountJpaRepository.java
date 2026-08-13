package kr.ai.tomas.account.adapter.out.persistence.repository;

import org.springframework.data.jpa.repository.JpaRepository;

import kr.ai.tomas.account.adapter.out.persistence.entity.AccountEntity;

public interface AccountJpaRepository extends JpaRepository<AccountEntity, String> {
}
