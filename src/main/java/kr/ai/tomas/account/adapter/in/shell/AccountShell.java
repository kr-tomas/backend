package kr.ai.tomas.account.adapter.in.shell;

import java.util.stream.IntStream;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.jline.tui.component.flow.SelectItem;

import kr.ai.tomas.account.application.port.in.FindAccountUseCase;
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
	private final ShellCustomerContext shellCustomerContext;
	private final ShellInput shellInput;
	private final ShellOutput shellOutput;

	@Command(name = "account find", description = "등록된 계좌 정보를 조회합니다.")
	public String findAccount() {
		final var accounts = findAccountUseCase.findAccounts(shellCustomerContext.customerId());
		if (accounts.isEmpty()) {
			return shellOutput.print("등록된 계좌가 없습니다.");
		}
		final ObjectId accountId = ObjectId.of(shellInput.select("조회할 계좌", IntStream.range(0, accounts.size())
			.mapToObj(index -> SelectItem.of((index + 1) + ". " + accounts.get(index).accountName()
				+ " / " + accounts.get(index).broker(), accounts.get(index).accountId().value()))
			.toList()));
		return shellOutput.print(findAccountUseCase.findAccount(shellCustomerContext.customerId(), accountId));
	}
}
