package kr.ai.tomas.account.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

/** 토스증권 실제 계좌의 계좌 일련번호를 저장합니다. */
@Getter
@Entity
@Table(name = "toss_brokerage_account", schema = "ACCT")
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class TossBrokerageAccountEntity {
	@Id
	@Column(name = "account_id", columnDefinition = "CHAR(32)")
	private String accountId;
	@Column(name = "account_sequence", nullable = false)
	private int accountSequence;

	public TossBrokerageAccountEntity(final String accountId, final int accountSequence) {
		this.accountId = accountId;
		this.accountSequence = accountSequence;
	}
}
