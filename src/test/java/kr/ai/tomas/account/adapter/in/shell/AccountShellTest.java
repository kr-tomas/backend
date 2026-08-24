package kr.ai.tomas.account.adapter.in.shell;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.shell.jline.tui.component.flow.SelectItem;

import kr.ai.tomas.account.application.port.in.FindAccountUseCase;
import kr.ai.tomas.account.application.result.AccountResult;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.shell.ShellCustomerContext;
import kr.ai.tomas.common.shell.ShellInput;
import kr.ai.tomas.common.shell.ShellOutput;

class AccountShellTest {
	private static final ObjectId CUSTOMER_ID = ObjectId.of("CUST-CSTM-20260823000000-aaaaaaaaaaa");
	private static final ObjectId ACCOUNT_ID = ObjectId.of("ACCT-ACNT-20260823000000-aaaaaaaaaaa");
	private final FindAccountUseCase findAccountUseCase = mock(FindAccountUseCase.class);
	private final ShellCustomerContext shellCustomerContext = new ShellCustomerContext();
	private final ShellInput shellInput = mock(ShellInput.class);
	private final ShellOutput shellOutput = mock(ShellOutput.class);
	private final AccountShell accountShell =
		new AccountShell(findAccountUseCase, shellCustomerContext, shellInput, shellOutput);

	@Test
	void 활성_고객의_계좌를_선택해_상세정보를_조회한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		final AccountResult account = account();
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(account));
		when(shellInput.select(eq("조회할 계좌"), anyList())).thenReturn(ACCOUNT_ID.value());
		when(findAccountUseCase.findAccount(CUSTOMER_ID, ACCOUNT_ID)).thenReturn(account);
		when(shellOutput.print(account)).thenReturn("account");
		final ArgumentCaptor<List<SelectItem>> items = ArgumentCaptor.forClass(List.class);

		assertThat(accountShell.findAccount()).isEqualTo("account");

		verify(shellInput).select(eq("조회할 계좌"), items.capture());
		assertThat(items.getValue()).extracting(SelectItem::name).containsExactly("1. 주식 계좌 / TOSS");
	}

	@Test
	void 활성_고객에게_계좌가_없으면_선택하지_않는다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of());
		when(shellOutput.print("등록된 계좌가 없습니다.")).thenReturn("empty");

		assertThat(accountShell.findAccount()).isEqualTo("empty");
		verifyNoInteractions(shellInput);
	}

	private AccountResult account() {
		return new AccountResult(ACCOUNT_ID, "TOSS", "1234567890", "주식 계좌", 1,
			BigDecimal.ZERO, Currency.KRW, List.of(), List.of());
	}
}
