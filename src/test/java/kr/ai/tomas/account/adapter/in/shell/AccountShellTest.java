package kr.ai.tomas.account.adapter.in.shell;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.math.BigDecimal;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.shell.jline.tui.component.flow.SelectItem;

import kr.ai.tomas.account.application.port.in.FindAccountUseCase;
import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.account.application.port.in.ManageAccountUseCase;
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
	private final ManageAccountUseCase manageAccountUseCase = mock(ManageAccountUseCase.class);
	private final ShellCustomerContext shellCustomerContext = new ShellCustomerContext();
	private final ShellInput shellInput = mock(ShellInput.class);
	private final ShellOutput shellOutput = mock(ShellOutput.class);
	private final AccountShell accountShell =
		new AccountShell(findAccountUseCase, manageAccountUseCase, shellCustomerContext, shellInput, shellOutput);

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

	@Test
	void 활성_고객에게_계좌를_등록한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(shellInput.required("증권사 코드")).thenReturn("KOREA_INVESTMENT");
		when(shellInput.required("계좌번호")).thenReturn("1234567890");
		when(shellInput.required("계좌명")).thenReturn("연금 계좌");
		when(shellInput.required("등록금액")).thenReturn("1000000");
		when(shellInput.select("통화", "KRW", "USD")).thenReturn("KRW");
		when(manageAccountUseCase.registerBrokerage(any())).thenReturn(ACCOUNT_ID);
		when(findAccountUseCase.findAccount(CUSTOMER_ID, ACCOUNT_ID)).thenReturn(account());
		when(shellOutput.print(any(AccountResult.class))).thenReturn("registered");
		final ArgumentCaptor<ManageAccountCommand.RegisterBrokerage> command =
			ArgumentCaptor.forClass(ManageAccountCommand.RegisterBrokerage.class);

		assertThat(accountShell.registerAccount()).isEqualTo("registered");

		verify(manageAccountUseCase).registerBrokerage(command.capture());
		assertThat(command.getValue().customerId()).isEqualTo(CUSTOMER_ID);
		assertThat(command.getValue().accountName()).isEqualTo("연금 계좌");
	}

	@Test
	void 선택한_계좌를_수정한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(account()));
		when(shellInput.select(eq("수정할 계좌"), anyList())).thenReturn(ACCOUNT_ID.value());
		when(shellInput.required("계좌명")).thenReturn("수정 계좌");
		when(shellInput.required("등록금액")).thenReturn("2000000");
		when(shellInput.select("통화", "KRW", "USD")).thenReturn("USD");
		when(findAccountUseCase.findAccount(CUSTOMER_ID, ACCOUNT_ID)).thenReturn(account());
		when(shellOutput.print(any(AccountResult.class))).thenReturn("updated");

		assertThat(accountShell.updateAccount()).isEqualTo("updated");

		verify(manageAccountUseCase).updateBrokerage(argThat(command -> command.customerId().equals(CUSTOMER_ID)
			&& command.accountId().equals(ACCOUNT_ID)
			&& command.accountName().equals("수정 계좌")
			&& command.currency() == Currency.USD));
	}

	@Test
	void 선택한_계좌를_제거한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(account()));
		when(shellInput.select(eq("제거할 계좌"), anyList())).thenReturn(ACCOUNT_ID.value());
		when(shellInput.select("계좌를 제거할까요?", "취소", "제거")).thenReturn("제거");
		when(shellOutput.print("계좌를 제거했습니다.")).thenReturn("deleted");

		assertThat(accountShell.deleteAccount()).isEqualTo("deleted");

		verify(manageAccountUseCase).deleteBrokerage(argThat(command -> command.customerId().equals(CUSTOMER_ID)
			&& command.accountId().equals(ACCOUNT_ID)));
	}

	@Test
	void 계좌_제거를_취소한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(account()));
		when(shellInput.select(eq("제거할 계좌"), anyList())).thenReturn(ACCOUNT_ID.value());
		when(shellInput.select("계좌를 제거할까요?", "취소", "제거")).thenReturn("취소");
		when(shellOutput.print("계좌 제거를 취소했습니다.")).thenReturn("cancelled");

		assertThat(accountShell.deleteAccount()).isEqualTo("cancelled");
		verify(manageAccountUseCase, never()).deleteBrokerage(any());
	}

	private AccountResult account() {
		return new AccountResult(ACCOUNT_ID, "TOSS", "1234567890", "주식 계좌", 1,
			BigDecimal.ZERO, Currency.KRW, List.of(), List.of());
	}
}
