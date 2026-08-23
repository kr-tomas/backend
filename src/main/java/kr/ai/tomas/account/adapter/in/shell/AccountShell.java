package kr.ai.tomas.account.adapter.in.shell;

import org.springframework.shell.core.command.annotation.Command;

import kr.ai.tomas.account.application.port.in.FindAccountUseCase;
import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.shell.ShellInput;
import kr.ai.tomas.common.shell.ShellOutput;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class AccountShell {
	private final FindAccountUseCase findAccountUseCase;
	private final ShellInput shellInput;
	private final ShellOutput shellOutput;

	@Command(name = "account find", description = "등록된 계좌 정보를 조회합니다.")
	public String findAccount() {
		return shellOutput.print(findAccountUseCase.findAccount(ObjectId.of(shellInput.required("계좌 ObjectId"))));
	}
}
