package kr.ai.tomas;

import org.assertj.core.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.modulith.core.ApplicationModules;
import org.springframework.modulith.docs.Documenter;

@SpringBootTest
class TomasApplicationTests {

	@Test
	void contextLoads() {
	}

	@Test
	void verifyModularity() {
		ApplicationModules modules = ApplicationModules.of(TomasApplication.class);
		modules.verify();
	}

	@Test
	void createDocumentation() {
		ApplicationModules modules = ApplicationModules.of(TomasApplication.class);
		Assertions.assertThatCode(() ->
			new Documenter(
				modules,
				Documenter.Options.defaults()
					.withOutputFolder("docs/spring-modulith")
			).writeDocumentation()).doesNotThrowAnyException();
	}
}