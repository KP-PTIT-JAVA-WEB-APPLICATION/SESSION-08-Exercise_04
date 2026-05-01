package com.ptit.exercise_04.validation;

import jakarta.validation.Constraint;
import jakarta.validation.Payload;
import java.lang.annotation.*;

@Documented
@Constraint(validatedBy = FieldMatchValidator.class)
// Target là TYPE: Nghĩa là Annotation này chỉ được đặt trên đầu Class hoặc Interface
@Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
@Retention(RetentionPolicy.RUNTIME)
public @interface FieldMatch {

    String message() default "Trường dữ liệu xác nhận không khớp";

    Class<?>[] groups() default {};

    Class<? extends Payload>[] payload() default {};

    // Trường thứ nhất cần so sánh (Ví dụ: "password")
    String first();

    // Trường thứ hai cần so sánh (Ví dụ: "confirmPassword")
    String second();

    // Khai báo một List để có thể gắn nhiều @FieldMatch trên cùng 1 class nếu cần
    @Target({ElementType.TYPE, ElementType.ANNOTATION_TYPE})
    @Retention(RetentionPolicy.RUNTIME)
    @Documented
    @interface List {
        FieldMatch[] value();
    }
}