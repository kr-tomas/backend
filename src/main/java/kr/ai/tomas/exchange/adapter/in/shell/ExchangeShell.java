package kr.ai.tomas.exchange.adapter.in.shell;

import java.math.BigDecimal;

import org.springframework.shell.core.command.annotation.Command;
import org.springframework.shell.core.command.annotation.Option;

import kr.ai.tomas.common.annotation.Adapter;
import kr.ai.tomas.common.annotation.AdapterType;
import kr.ai.tomas.common.annotation.NonProductionProfile;
import kr.ai.tomas.common.currency.Currency;
import kr.ai.tomas.common.shell.ShellOutput;
import kr.ai.tomas.exchange.application.command.FindExchangeRateCommand;
import kr.ai.tomas.exchange.application.port.in.FindExchangeRateUseCase;
import lombok.RequiredArgsConstructor;

@NonProductionProfile
@Adapter(type = AdapterType.IN)
@RequiredArgsConstructor
public class ExchangeShell {
	private final FindExchangeRateUseCase findExchangeRateUseCase;
	private final ShellOutput shellOutput;

	@Command(name = "exchange rate", description = "최신 환율과 환산 금액을 조회합니다.")
	public String findExchangeRate(
		@Option(longName = "base", defaultValue = "USD") final Currency baseCurrency,
		@Option(longName = "quote", defaultValue = "KRW") final Currency quoteCurrency,
		@Option(longName = "amount", defaultValue = "1") final BigDecimal amount
	) {
		return shellOutput.print(findExchangeRateUseCase.findExchangeRate(
			new FindExchangeRateCommand(baseCurrency, quoteCurrency, amount)));
	}
}
