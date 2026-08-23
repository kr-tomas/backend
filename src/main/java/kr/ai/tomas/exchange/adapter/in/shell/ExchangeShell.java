package kr.ai.tomas.exchange.adapter.in.shell;

import java.math.BigDecimal;

import org.springframework.shell.core.command.annotation.Command;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.shell.ShellInput;
import kr.ai.tomas.common.shell.ShellOutput;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.application.port.in.FindExchangeRateUseCase;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class ExchangeShell {
	private final FindExchangeRateUseCase findExchangeRateUseCase;
	private final ShellInput shellInput;
	private final ShellOutput shellOutput;

	@Command(name = "exchange rate", description = "최신 환율과 환산 금액을 조회합니다.")
	public String findExchangeRate() {
		final Currency baseCurrency = Currency.valueOf(shellInput.select("기준 통화", "USD", "KRW"));
		final Currency quoteCurrency = Currency.valueOf(shellInput.select("상대 통화", "KRW", "USD"));
		final BigDecimal amount = new BigDecimal(shellInput.defaulted("금액", "1"));
		return shellOutput.print(findExchangeRateUseCase.findExchangeRate(
			new FindExchangeRateCommand(baseCurrency, quoteCurrency, amount)));
	}
}
