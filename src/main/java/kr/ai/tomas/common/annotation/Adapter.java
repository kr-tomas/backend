package kr.ai.tomas.common.annotation;

import java.lang.annotation.Documented;
import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

import org.springframework.core.annotation.AliasFor;
import org.springframework.stereotype.Component;

@Target(ElementType.TYPE)
@Retention(RetentionPolicy.RUNTIME)
@Documented
@Component
public @interface Adapter {
	/**
	 * {@link Component#value} 속성의 별칭입니다.
	 */
	@AliasFor(annotation = Component.class)
	String value() default "";

	AdapterType type();
}
