package com.example.common.validation;

import com.example.common.validation.ModVersionValidator;
import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Constraint(validatedBy = ModVersionValidator.class)
@Target({ElementType.FIELD})
@Retention(RetentionPolicy.RUNTIME)
public @interface ValidModVersion {
    String message() default "Версія має бути у форматі чисел, наприклад '1.0' або 'v1.0'";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}