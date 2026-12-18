package student_reg;

import java.lang.annotation.ElementType;
import java.lang.annotation.Retention;
import java.lang.annotation.RetentionPolicy;
import java.lang.annotation.Target;

/**
 * Links an automated test method to a known Deliverable 5 defect ID.
 * Tests annotated with {@code @KnownDefect} intentionally assert the
 * expected specification behavior (no fake passes).
 */
@Retention(RetentionPolicy.RUNTIME)
@Target(ElementType.METHOD)
public @interface KnownDefect {
    String id();
    String description() default "";
}
