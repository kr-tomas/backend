package kr.ai.tomas;

import static org.assertj.core.api.Assertions.*;

import java.util.Set;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.shell.core.command.CommandRegistry;
import org.springframework.test.context.ActiveProfiles;

@ActiveProfiles("local")
@SpringBootTest(properties = {"server.port=0", "tomas.shell.setup.enabled=false"})
class ShellCommandRegistrationTest {
	private static final Set<String> API_COMMANDS = Set.of(
		"status",
		"account find", "account register", "account update", "account delete", "account transfer",
		"agent start", "agent send", "agent find",
		"analysis fear-greed", "analysis reference-rates",
		"customer register", "customer find", "customer use", "customer current",
		"customer broker-register", "customer llm-register",
		"customer auto-trading-llm", "customer scheduled-job",
		"exchange rate",
		"email send",
		"report macroeconomic", "report portfolio", "report markdown", "report pdf", "report email",
		"trading accounts", "trading balance", "trading holdings", "trading markets", "trading market",
		"trading prices", "trading candles", "trading trades", "trading orderbook", "trading price-limits",
		"trading stocks", "trading stocks-all", "trading warnings",
		"trading orders", "trading order", "trading order-place", "trading order-amend", "trading order-cancel"
	);

	@Autowired
	private CommandRegistry commandRegistry;

	@Test
	void 모든_API에_대응하는_Shell_명령을_등록한다() {
		assertThat(API_COMMANDS).allSatisfy(command ->
			assertThat(commandRegistry.getCommandByName(command)).as(command).isNotNull());
	}
}
