package kr.ai.tomas.customer.adapter.in.shell;

import static org.assertj.core.api.Assertions.*;
import static org.mockito.Mockito.*;

import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.Test;
import org.mockito.ArgumentCaptor;
import org.springframework.shell.jline.tui.component.flow.SelectItem;

import kr.ai.tomas.common.persistence.ObjectId;
import kr.ai.tomas.common.shell.ShellCustomerContext;
import kr.ai.tomas.common.shell.ShellInput;
import kr.ai.tomas.common.shell.ShellOutput;
import kr.ai.tomas.customer.application.command.ManageCustomerCommand;
import kr.ai.tomas.customer.application.port.in.FindCustomerConfigurationUseCase;
import kr.ai.tomas.customer.application.port.in.FindCustomerUseCase;
import kr.ai.tomas.customer.application.port.in.ManageCustomerUseCase;
import kr.ai.tomas.customer.application.result.BrokerCredentialResult;
import kr.ai.tomas.customer.application.result.CustomerResult;

class CustomerShellTest {
	private static final ObjectId CUSTOMER_ID = ObjectId.of("CUST-CSTM-20260823000000-aaaaaaaaaaa");
	private final FindCustomerUseCase findCustomerUseCase = mock(FindCustomerUseCase.class);
	private final FindCustomerConfigurationUseCase findConfigurationUseCase =
		mock(FindCustomerConfigurationUseCase.class);
	private final ManageCustomerUseCase manageCustomerUseCase = mock(ManageCustomerUseCase.class);
	private final ShellCustomerContext shellCustomerContext = new ShellCustomerContext();
	private final ShellInput shellInput = mock(ShellInput.class);
	private final ShellOutput shellOutput = mock(ShellOutput.class);
	private final CustomerShell customerShell = new CustomerShell(findCustomerUseCase, findConfigurationUseCase,
		manageCustomerUseCase, shellCustomerContext, shellInput, shellOutput);

	@Test
	void 증권사를_선택해_인증정보를_등록한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findConfigurationUseCase.findBrokerCredential(eq(CUSTOMER_ID), anyString())).thenReturn(Optional.empty());
		when(shellInput.select(eq("등록할 증권사"), anyList())).thenReturn("TOSS");
		when(shellInput.required("Client ID")).thenReturn("client-id");
		when(shellInput.secret("Client secret")).thenReturn("client-secret");
		when(shellOutput.print(null)).thenReturn("OK");

		assertThat(customerShell.registerBroker()).isEqualTo("OK");

		verify(manageCustomerUseCase).registerBroker(new ManageCustomerCommand.RegisterBroker(
			CUSTOMER_ID, "TOSS", "client-id", "client-secret"));
	}

	@Test
	void 등록된_증권사와_준비중인_증권사를_선택_목록에_표시한다() {
		shellCustomerContext.use(CUSTOMER_ID);
		when(findConfigurationUseCase.findBrokerCredential(CUSTOMER_ID, "TOSS"))
			.thenReturn(Optional.of(new BrokerCredentialResult(CUSTOMER_ID, "TOSS", "id", "secret")));
		when(findConfigurationUseCase.findBrokerCredential(CUSTOMER_ID, "KIWOOM")).thenReturn(Optional.empty());
		when(findConfigurationUseCase.findBrokerCredential(CUSTOMER_ID, "KOREA_INVESTMENT"))
			.thenReturn(Optional.empty());
		when(shellInput.select(eq("등록할 증권사"), anyList())).thenReturn("TOSS");
		when(shellInput.required(anyString())).thenReturn("id");
		when(shellInput.secret(anyString())).thenReturn("secret");
		final ArgumentCaptor<List<SelectItem>> items = ArgumentCaptor.forClass(List.class);

		customerShell.registerBroker();

		verify(shellInput).select(eq("등록할 증권사"), items.capture());
		assertThat(items.getValue()).extracting(SelectItem::name)
			.containsExactly("토스증권 (등록됨)", "키움증권 (준비중)", "한국투자증권 (준비중)");
		assertThat(items.getValue()).extracting(SelectItem::enabled)
			.containsExactly(true, false, false);
	}

	@Test
	void 고객을_선택하면_이후_명령의_활성_고객으로_사용한다() {
		when(findCustomerUseCase.findCustomers()).thenReturn(List.of(customer()));
		when(shellInput.select(eq("사용할 고객"), anyList())).thenReturn(CUSTOMER_ID.value());
		when(findCustomerUseCase.findCustomer(CUSTOMER_ID)).thenReturn(customer());
		when(shellOutput.print(customer())).thenReturn("customer");

		assertThat(customerShell.useCustomer()).isEqualTo("customer");
		assertThat(shellCustomerContext.customerId()).isEqualTo(CUSTOMER_ID);
		assertThat(shellCustomerContext.nickname()).isEqualTo("토마스");
	}

	@Test
	void 등록된_고객이_없으면_선택하지_않는다() {
		when(findCustomerUseCase.findCustomers()).thenReturn(List.of());
		when(shellOutput.print("등록된 고객이 없습니다. customer register를 먼저 실행하세요.")).thenReturn("empty");

		assertThat(customerShell.useCustomer()).isEqualTo("empty");
		verifyNoInteractions(manageCustomerUseCase);
	}

	private CustomerResult customer() {
		return new CustomerResult(CUSTOMER_ID, "토마스", "customer@example.com", List.of(), List.of());
	}
}
