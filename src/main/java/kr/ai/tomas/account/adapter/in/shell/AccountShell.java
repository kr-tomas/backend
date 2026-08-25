package kr.ai.tomas.account.adapter.in.shell;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.IntStream;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.jline.tui.component.flow.SelectItem;

import kr.ai.tomas.account.application.command.ManageAccountCommand;
import kr.ai.tomas.account.application.port.in.FindAccountUseCase;
import kr.ai.tomas.account.application.port.in.ManageAccountUseCase;
import kr.ai.tomas.account.application.result.AccountResult;
import kr.ai.tomas.account.domain.type.VirtualAccountSubject;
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
		final AccountSelection selection = selectAccountTree(accounts);
		return printAccount(findAccountUseCase.findAccount(shellCustomerContext.customerId(), selection.accountId()),
			selection.virtual());
	}

	@Command(name = "account register", description = "현재 고객의 실제 계좌에 가상계좌를 추가합니다.")
	public String registerAccount() {
		final List<AccountResult> accounts = findAccountUseCase.findAccounts(shellCustomerContext.customerId());
		if (accounts.isEmpty()) {
			return shellOutput.print("등록된 실제 계좌가 없습니다. 증권사 OPEN API 연동을 먼저 완료해주세요.");
		}
		final ObjectId accountId = manageAccountUseCase.registerVirtual(ManageAccountCommand.RegisterVirtual.builder()
			.customerId(shellCustomerContext.customerId())
			.brokerageAccountId(selectBrokerageAccount(accounts))
			.subjectCode(subjectCode())
			.accountName(shellInput.required("계좌명"))
			.build());
		return printAccount(findAccountUseCase.findAccount(shellCustomerContext.customerId(), accountId), true);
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
			.build());
		return printAccount(findAccountUseCase.findAccount(shellCustomerContext.customerId(), accountId), true);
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

	@Command(name = "account transfer", description = "같은 실제 계좌 계층 안에서 금액을 이체합니다.")
	public String transfer() {
		final List<AccountResult> accounts = findAccountUseCase.findAccounts(shellCustomerContext.customerId());
		if (accounts.isEmpty()) {
			return shellOutput.print("등록된 계좌가 없습니다.");
		}
		final ObjectId sourceAccountId = selectAccountTree("출금 계좌", accounts).accountId();
		final ObjectId targetAccountId = selectAccountTree("입금 계좌", accounts).accountId();
		manageAccountUseCase.transfer(ManageAccountCommand.Transfer.builder()
			.customerId(shellCustomerContext.customerId())
			.sourceAccountId(sourceAccountId)
			.targetAccountId(targetAccountId)
			.amount(new BigDecimal(shellInput.required("이체 금액")))
			.build());
		return shellOutput.print("계좌 이체를 완료했습니다.");
	}

	private ObjectId selectBrokerageAccount(final List<AccountResult> accounts) {
		return ObjectId.of(shellInput.select("가상계좌를 추가할 실제 계좌", IntStream.range(0, accounts.size())
			.mapToObj(index -> SelectItem.of(accountLabel(index + 1, accounts.get(index)),
				accounts.get(index).accountId().value()))
			.toList()));
	}

	private AccountSelection selectAccountTree(final List<AccountResult> accounts) {
		return selectAccountTree("조회할 계좌", accounts);
	}

	private AccountSelection selectAccountTree(final String label, final List<AccountResult> accounts) {
		final List<AccountSelection> selections = IntStream.range(0, accounts.size())
			.mapToObj(index -> accountSelections(index + 1, accounts.get(index)))
			.flatMap(List::stream)
			.toList();
		final String accountId = shellInput.select(label, selections.stream()
			.map(selection -> SelectItem.of(selection.label(), selection.accountId().value()))
			.toList());
		return selections.stream()
			.filter(selection -> selection.accountId().value().equals(accountId))
			.findFirst()
			.orElseThrow();
	}

	private List<AccountSelection> accountSelections(final int accountNumber, final AccountResult account) {
		final List<AccountSelection> items = new ArrayList<>();
		items.add(new AccountSelection(account.accountId(), accountLabel(accountNumber, account), false));
		IntStream.range(0, account.virtualAccounts().size())
			.mapToObj(index -> new AccountSelection(account.virtualAccounts().get(index).accountId(),
				"     ├─── " + accountNumber + "." + (index + 1) + ". "
					+ accountDetails(account.broker(),
					account.virtualAccounts().get(index).accountNumber(),
					account.virtualAccounts().get(index).accountName()), true))
			.forEach(items::add);
		return items;
	}

	private String accountLabel(final int number, final AccountResult account) {
		return number + ". " + accountDetails(account.broker(), account.accountNumber(), account.accountName());
	}

	private String accountDetails(final String broker, final String accountNumber, final String accountName) {
		return brokerName(broker) + " / " + accountNumber + " / " + accountName;
	}

	private String brokerName(final String broker) {
		return switch (broker) {
			case "TOSS" -> "토스증권";
			case "KIWOOM" -> "키움증권";
			case "KOREA_INVESTMENT" -> "한국투자증권";
			default -> broker;
		};
	}

	private String subjectCode() {
		final List<SelectItem> subjects = java.util.Arrays.stream(VirtualAccountSubject.values())
			.map(subject -> SelectItem.of(subject.label(), subject.getCode()))
			.toList();
		return shellInput.select("계좌 종류", subjects);
	}

	private String printAccount(final AccountResult account, final boolean virtual) {
		final StringBuilder text = new StringBuilder()
			.append("계좌 구분 : ").append(virtual ? "가상 계좌" : "실제 계좌").append('\n')
			.append("증권사    : ").append(brokerName(account.broker())).append('\n')
			.append("계좌번호  : ").append(account.accountNumber()).append('\n')
			.append("계좌명    : ").append(account.accountName()).append('\n')
			.append("잔액      : ").append(account.registeredAmount().toPlainString()).append(' ')
			.append(account.currency());
		if (!account.virtualAccounts().isEmpty()) {
			text.append("\n\n가상 계좌");
			account.virtualAccounts().forEach(virtualAccount -> text.append('\n')
				.append("- ").append(virtualAccount.accountName())
				.append(" / ").append(virtualAccount.accountNumber())
				.append(" / ").append(virtualAccount.registeredAmount().toPlainString())
				.append(' ').append(virtualAccount.currency()));
		}
		if (!account.holdings().isEmpty()) {
			text.append("\n\n보유 종목");
			account.holdings().forEach(holding -> text.append('\n')
				.append("- ").append(holding.market()).append(" / ").append(holding.symbol())
				.append(" / ").append(holding.quantity().toPlainString()).append("주")
				.append(" / 평균 ").append(holding.averagePrice().toPlainString())
				.append(' ').append(holding.currency()));
		}
		return shellOutput.print(text.toString());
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

	private record VirtualAccountSelection(AccountResult account, AccountResult.VirtualAccount virtualAccount) {
		private String label() {
			return virtualAccount.accountName() + " / " + account.accountName() + " / " + account.broker();
		}

		private ObjectId accountId() {
			return virtualAccount.accountId();
		}
	}

	private record AccountSelection(ObjectId accountId, String label, boolean virtual) {
	}
}
