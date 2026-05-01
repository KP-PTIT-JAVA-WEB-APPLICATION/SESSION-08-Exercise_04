package com.ptit.exercise_04.validation;

import jakarta.validation.ConstraintValidator;
import jakarta.validation.ConstraintValidatorContext;
import org.springframework.beans.BeanWrapperImpl;

public class FieldMatchValidator implements ConstraintValidator<FieldMatch, Object> {

    private String firstFieldName;
    private String secondFieldName;
    private String message;

    @Override
    public void initialize(final FieldMatch constraintAnnotation) {
        // Lấy tên 2 biến cấu hình từ Annotation
        firstFieldName = constraintAnnotation.first();
        secondFieldName = constraintAnnotation.second();
        message = constraintAnnotation.message();
    }

    @Override
    public boolean isValid(final Object value, final ConstraintValidatorContext context) {
        try {
            // Dùng Reflection (thông qua Spring BeanWrapper) để lấy giá trị thực tế của 2 trường
            Object firstObj = new BeanWrapperImpl(value).getPropertyValue(firstFieldName);
            Object secondObj = new BeanWrapperImpl(value).getPropertyValue(secondFieldName);

            /* * [XỬ LÝ BẪY NullPointerException]
             * 1. Nếu cả 2 đều null -> Trả về true (Nhường việc báo lỗi null cho @NotNull ở từng field)
             * 2. Nếu firstObj không null, an toàn để gọi hàm .equals(secondObj)
             */
            boolean isValid = firstObj == null && secondObj == null 
                              || firstObj != null && firstObj.equals(secondObj);

            // Tùy chỉnh việc hiển thị lỗi: Map lỗi trực tiếp vào trường 'secondFieldName' 
            // thay vì báo lỗi chung chung ở cấp độ Class.
            if (!isValid) {
                context.disableDefaultConstraintViolation();
                context.buildConstraintViolationWithTemplate(message)
                       .addPropertyNode(secondFieldName) // Trỏ lỗi thẳng vào field confirmPassword
                       .addConstraintViolation();
            }

            return isValid;

        } catch (final Exception ignore) {
            // Bỏ qua ngoại lệ Reflection và xem như validate lỗi nếu không tìm thấy tên biến
            return false;
        }
    }
}