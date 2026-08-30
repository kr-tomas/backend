package kr.ai.tomas.account.adapter.out.persistence.entity;

import static org.assertj.core.api.Assertions.*;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;

import kr.ai.tomas.account.domain.exception.AccountErrorCode;
import kr.ai.tomas.account.domain.exception.AccountException;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.ObjectId;

class VirtualAccountEntityTest {
	@Test
	void 가상계좌번호가_20자를_초과하면_예외가_발생한다() {
		assertThatThrownBy(() -> VirtualAccountEntity.builder()
			.accountId(ObjectId.of("ACCT-VACT-20260825000000-aaaaaaaaaaa"))
			.accountNumber("123456789012345678901")
			.accountName("전략 계좌")
			.registeredAmount(BigDecimal.ZERO)
			.currency(Currency.KRW)
			.build())
			.isInstanceOf(AccountException.class)
			.extracting("code")
			.isEqualTo(AccountErrorCode.VIRTUAL_ACCOUNT_NUMBER_TOO_LONG.getCode());
	}
}
