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
	private static final ObjectId VIRTUAL_ACCOUNT_ID = ObjectId.of("ACCT-VACT-20260823000000-bbbbbbbbbbb");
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
		final AccountResult account = accountWithVirtual();
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(account));
		when(shellInput.select(eq("조회할 계좌"), anyList())).thenReturn(ACCOUNT_ID.value());
		when(findAccountUseCase.findAccount(CUSTOMER_ID, ACCOUNT_ID)).thenReturn(account);
		when(shellOutput.print(anyString())).thenReturn("account");
		final ArgumentCaptor<List<SelectItem>> items = ArgumentCaptor.forClass(List.class);

		assertThat(accountShell.findAccount()).isEqualTo("account");

		verify(shellInput).select(eq("조회할 계좌"), items.capture());
		assertThat(items.getValue()).extracting(SelectItem::name).containsExactly(
			"1. 토스증권 / 1234567890 / 주식 계좌",
			"     ├─── 1.1. 토스증권 / 271-01-12345678-0 / 연금 계좌");
		assertThat(items.getValue()).extracting(SelectItem::item)
			.containsExactly(ACCOUNT_ID.value(), VIRTUAL_ACCOUNT_ID.value());
	}

	@Test
	void 트리에서_가상계좌를_선택해_상세정보를_조회한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		final AccountResult virtualAccount = virtualAccountResult();
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(accountWithVirtual()));
		when(shellInput.select(eq("조회할 계좌"), anyList())).thenReturn(VIRTUAL_ACCOUNT_ID.value());
		when(findAccountUseCase.findAccount(CUSTOMER_ID, VIRTUAL_ACCOUNT_ID)).thenReturn(virtualAccount);
		when(shellOutput.print(anyString())).thenReturn("virtual-account");

		assertThat(accountShell.findAccount()).isEqualTo("virtual-account");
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
	void 활성_고객의_실제계좌에_가상계좌를_등록한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(account()));
		when(shellInput.select(eq("가상계좌를 추가할 실제 계좌"), anyList())).thenReturn(ACCOUNT_ID.value());
		when(shellInput.select(eq("계좌 종류"), anyList())).thenReturn("01");
		when(shellInput.required("계좌명")).thenReturn("연금 계좌");
		when(manageAccountUseCase.registerVirtual(any())).thenReturn(VIRTUAL_ACCOUNT_ID);
		when(findAccountUseCase.findAccount(CUSTOMER_ID, VIRTUAL_ACCOUNT_ID)).thenReturn(virtualAccountResult());
		when(shellOutput.print(anyString())).thenReturn("registered");
		final ArgumentCaptor<ManageAccountCommand.RegisterVirtual> command =
			ArgumentCaptor.forClass(ManageAccountCommand.RegisterVirtual.class);

		assertThat(accountShell.registerAccount()).isEqualTo("registered");

		verify(manageAccountUseCase).registerVirtual(command.capture());
		assertThat(command.getValue().customerId()).isEqualTo(CUSTOMER_ID);
		assertThat(command.getValue().brokerageAccountId()).isEqualTo(ACCOUNT_ID);
		assertThat(command.getValue().subjectCode()).isEqualTo("01");
		assertThat(command.getValue().accountName()).isEqualTo("연금 계좌");
	}

	@Test
	void 실제계좌가_없으면_가상계좌를_등록하지_않는다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of());
		when(shellOutput.print("등록된 실제 계좌가 없습니다. 증권사 OPEN API 연동을 먼저 완료해주세요."))
			.thenReturn("empty");

		assertThat(accountShell.registerAccount()).isEqualTo("empty");
		verifyNoInteractions(manageAccountUseCase);
	}

	@Test
	void 가상계좌_선택목록에_가상계좌명과_실제계좌정보를_표시한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(accountWithVirtual()));
		when(shellInput.select(eq("수정할 가상계좌"), anyList())).thenReturn(VIRTUAL_ACCOUNT_ID.value());
		when(shellInput.required("계좌명")).thenReturn("수정 계좌");
		when(findAccountUseCase.findAccount(CUSTOMER_ID, VIRTUAL_ACCOUNT_ID)).thenReturn(virtualAccountResult());
		when(shellOutput.print(anyString())).thenReturn("updated");
		final ArgumentCaptor<List<SelectItem>> items = ArgumentCaptor.forClass(List.class);

		accountShell.updateAccount();

		verify(shellInput).select(eq("수정할 가상계좌"), items.capture());
		assertThat(items.getValue()).extracting(SelectItem::name)
			.containsExactly("1. 연금 계좌 / 주식 계좌 / TOSS");
	}

	@Test
	void 선택한_가상계좌를_수정한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(accountWithVirtual()));
		when(shellInput.select(eq("수정할 가상계좌"), anyList())).thenReturn(VIRTUAL_ACCOUNT_ID.value());
		when(shellInput.required("계좌명")).thenReturn("수정 계좌");
		when(findAccountUseCase.findAccount(CUSTOMER_ID, VIRTUAL_ACCOUNT_ID)).thenReturn(virtualAccountResult());
		when(shellOutput.print(anyString())).thenReturn("updated");

		assertThat(accountShell.updateAccount()).isEqualTo("updated");

		verify(manageAccountUseCase).updateVirtual(argThat(command -> command.customerId().equals(CUSTOMER_ID)
			&& command.accountId().equals(VIRTUAL_ACCOUNT_ID)
			&& command.accountName().equals("수정 계좌")));
	}

	@Test
	void 선택한_가상계좌를_제거한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(accountWithVirtual()));
		when(shellInput.select(eq("제거할 가상계좌"), anyList())).thenReturn(VIRTUAL_ACCOUNT_ID.value());
		when(shellInput.select("가상계좌를 제거할까요?", "취소", "제거")).thenReturn("제거");
		when(shellOutput.print("가상계좌를 제거했습니다.")).thenReturn("deleted");

		assertThat(accountShell.deleteAccount()).isEqualTo("deleted");

		verify(manageAccountUseCase).deleteVirtual(argThat(command -> command.customerId().equals(CUSTOMER_ID)
			&& command.accountId().equals(VIRTUAL_ACCOUNT_ID)));
	}

	@Test
	void 가상계좌_제거를_취소한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(accountWithVirtual()));
		when(shellInput.select(eq("제거할 가상계좌"), anyList())).thenReturn(VIRTUAL_ACCOUNT_ID.value());
		when(shellInput.select("가상계좌를 제거할까요?", "취소", "제거")).thenReturn("취소");
		when(shellOutput.print("가상계좌 제거를 취소했습니다.")).thenReturn("cancelled");

		assertThat(accountShell.deleteAccount()).isEqualTo("cancelled");
		verify(manageAccountUseCase, never()).deleteVirtual(any());
	}

	@Test
	void 가상계좌가_없으면_수정하지_않는다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(account()));
		when(shellOutput.print("등록된 가상계좌가 없습니다.")).thenReturn("empty");

		assertThat(accountShell.updateAccount()).isEqualTo("empty");
		verifyNoInteractions(manageAccountUseCase);
	}

	@Test
	void 계좌를_선택해_금액을_이체한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findAccountUseCase.findAccounts(CUSTOMER_ID)).thenReturn(List.of(accountWithVirtual()));
		when(shellInput.select(eq("출금 계좌"), anyList())).thenReturn(ACCOUNT_ID.value());
		when(shellInput.select(eq("입금 계좌"), anyList())).thenReturn(VIRTUAL_ACCOUNT_ID.value());
		when(shellInput.required("이체 금액")).thenReturn("100000");
		when(shellOutput.print("계좌 이체를 완료했습니다.")).thenReturn("transferred");

		assertThat(accountShell.transfer()).isEqualTo("transferred");

		verify(manageAccountUseCase).transfer(argThat(command -> command.customerId().equals(CUSTOMER_ID)
			&& command.sourceAccountId().equals(ACCOUNT_ID)
			&& command.targetAccountId().equals(VIRTUAL_ACCOUNT_ID)
			&& command.amount().compareTo(BigDecimal.valueOf(100_000)) == 0));
	}

	private AccountResult account() {
		return new AccountResult(ACCOUNT_ID, "TOSS", "1234567890", "주식 계좌", 1,
			BigDecimal.ZERO, Currency.KRW, List.of(), List.of());
	}

	private AccountResult accountWithVirtual() {
		return new AccountResult(ACCOUNT_ID, "TOSS", "1234567890", "주식 계좌", 1,
			BigDecimal.ZERO, Currency.KRW, List.of(virtualAccount()), List.of());
	}

	private AccountResult virtualAccountResult() {
		return new AccountResult(VIRTUAL_ACCOUNT_ID, "TOSS", "271-01-12345678-0", "연금 계좌", 1,
			BigDecimal.ZERO, Currency.KRW, List.of(), List.of());
	}

	private AccountResult.VirtualAccount virtualAccount() {
		return new AccountResult.VirtualAccount(VIRTUAL_ACCOUNT_ID, "271-01-12345678-0", "연금 계좌",
			BigDecimal.ZERO, Currency.KRW);
	}
}
