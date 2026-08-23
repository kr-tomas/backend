@org.springframework.modulith.ApplicationModule(
	allowedDependencies = {"common", "account::api", "agent::api", "analysis::api", "customer::api", "customer::events", "infrastructure"},
	displayName = "Trading(증권)"
)
package kr.ai.tomas.trading;
