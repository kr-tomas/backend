package kr.ai.tomas.account.adapter.in.shell;

import java.math.BigDecimal;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.jline.tui.component.flow.SelectItem;

import kr.ai.tomas.account.application.port.in.FindAccountUseCase;
import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.account.application.port.in.ManageAccountUseCase;
import kr.ai.tomas.account.application.result.AccountResult;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.shell.ShellCustomerContext;
import kr.ai.tomas.common.shell.ShellInput;
import kr.ai.tomas.common.shell.ShellOutput;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class AccountShell {
	private final FindAccountUseCase findAccountUseCase;
	private final ManageAccountUseCase manageAccountUseCase;
	private final ShellCustomerContext shellCustomerContext;
	private final ShellInput shellInput;
	private final ShellOutput shellOutput;

	@Command(name = "account find", description = "등록된 계좌 정보를 조회합니다.")
	public String findAccount() {
		final var accounts = findAccountUseCase.findAccounts(shellCustomerContext.customerId());
		if (accounts.isEmpty()) {
			return shellOutput.print("등록된 계좌가 없습니다.");
		}
		final ObjectId accountId = selectAccount("조회할 계좌", accounts);
		return shellOutput.print(findAccountUseCase.findAccount(shellCustomerContext.customerId(), accountId));
	}

	@Command(name = "account register", description = "현재 고객의 실제 계좌에 가상계좌를 추가합니다.")
	public String registerAccount() {
		final List<AccountResult> accounts = findAccountUseCase.findAccounts(shellCustomerContext.customerId());
		if (accounts.isEmpty()) {
			return shellOutput.print("등록된 실제 계좌가 없습니다. 증권사 OPEN API 연동을 먼저 완료해주세요.");
		}
		final ObjectId accountId = manageAccountUseCase.registerVirtual(ManageAccountCommand.RegisterVirtual.builder()
			.customerId(shellCustomerContext.customerId())
			.brokerageAccountId(selectAccount("가상계좌를 추가할 실제 계좌", accounts))
			.subjectCode(shellInput.required("과목코드 (숫자 2자리)"))
			.accountName(shellInput.required("계좌명"))
			.registeredAmount(new BigDecimal(shellInput.required("등록금액")))
			.currency(currency())
			.build());
		return shellOutput.print(findAccountUseCase.findAccount(shellCustomerContext.customerId(), accountId));
	}

	@Command(name = "account update", description = "현재 고객의 가상계좌를 수정합니다.")
	public String updateAccount() {
		final List<AccountResult> accounts = findAccountUseCase.findAccounts(shellCustomerContext.customerId());
		if (virtualAccounts(accounts).isEmpty()) {
			return shellOutput.print("등록된 가상계좌가 없습니다.");
		}
		final ObjectId accountId = selectVirtualAccount("수정할 가상계좌", accounts);
		manageAccountUseCase.updateVirtual(ManageAccountCommand.UpdateVirtual.builder()
			.customerId(shellCustomerContext.customerId())
			.accountId(accountId)
			.accountName(shellInput.required("계좌명"))
			.registeredAmount(new BigDecimal(shellInput.required("등록금액")))
			.currency(currency())
			.build());
		return shellOutput.print(findAccountUseCase.findAccount(shellCustomerContext.customerId(), accountId));
	}

	@Command(name = "account delete", description = "현재 고객의 가상계좌를 제거합니다.")
	public String deleteAccount() {
		final List<AccountResult> accounts = findAccountUseCase.findAccounts(shellCustomerContext.customerId());
		if (virtualAccounts(accounts).isEmpty()) {
			return shellOutput.print("등록된 가상계좌가 없습니다.");
		}
		final ObjectId accountId = selectVirtualAccount("제거할 가상계좌", accounts);
		if (!"제거".equals(shellInput.select("가상계좌를 제거할까요?", "취소", "제거"))) {
			return shellOutput.print("가상계좌 제거를 취소했습니다.");
		}
		manageAccountUseCase.deleteVirtual(ManageAccountCommand.DeleteVirtual.builder()
			.customerId(shellCustomerContext.customerId())
			.accountId(accountId)
			.build());
		return shellOutput.print("가상계좌를 제거했습니다.");
	}

	private ObjectId selectAccount(final String label, final List<AccountResult> accounts) {
		return ObjectId.of(shellInput.select(label, IntStream.range(0, accounts.size())
			.mapToObj(index -> SelectItem.of((index + 1) + ". " + accounts.get(index).accountName()
				+ " / " + accounts.get(index).broker(), accounts.get(index).accountId().value()))
			.toList()));
	}

	private ObjectId selectVirtualAccount(final String label, final List<AccountResult> accounts) {
		final List<VirtualAccountSelection> virtualAccounts = accounts.stream()
			.flatMap(account -> account.virtualAccounts().stream()
				.map(virtualAccount -> new VirtualAccountSelection(account, virtualAccount)))
			.toList();
		return ObjectId.of(shellInput.select(label, IntStream.range(0, virtualAccounts.size())
			.mapToObj(index -> SelectItem.of((index + 1) + ". " + virtualAccounts.get(index).label(),
				virtualAccounts.get(index).accountId().value()))
			.toList()));
	}

	private List<AccountResult.VirtualAccount> virtualAccounts(final List<AccountResult> accounts) {
		return accounts.stream()
			.flatMap(account -> account.virtualAccounts().stream())
			.toList();
	}

	private Currency currency() {
		return Currency.valueOf(shellInput.select("통화", Currency.KRW.name(), Currency.USD.name()));
	}

	private record VirtualAccountSelection(AccountResult account, AccountResult.VirtualAccount virtualAccount) {
		private String label() {
			return virtualAccount.accountName() + " / " + account.accountName() + " / " + account.broker();
		}

		private ObjectId accountId() {
			return virtualAccount.accountId();
		}
	}
}
