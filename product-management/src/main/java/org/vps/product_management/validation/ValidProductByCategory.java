package org.vps.product_management.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;

import java.lang.annotation.*;

@Target({ElementType.TYPE})
@Retention(RetentionPolicy.RUNTIME)
@Constraint(validatedBy = ProductCategoryValidator.class)
@Documented
public @interface ValidProductByCategory {
    String message() default "La catégorie est obligatoire";
    Class<?>[] groups() default {};
    Class<? extends Payload>[] payload() default {};
}
