# 📑 BÁO CÁO PHÂN TÍCH VÀ THIẾT KẾ GIẢI PHÁP

## Bài 4: Xử lý Validation chéo (Cross-field Validation) – Nỗi đau "Mật khẩu không khớp"

---

## 1. Bối cảnh & Nghiệp vụ

Trong hầu hết các hệ thống đăng ký tài khoản, người dùng cần nhập `username`, `password` và `confirmPassword`. Trường `confirmPassword` được tạo ra nhằm đảm bảo người dùng nhập đúng mật khẩu mong muốn trước khi tạo tài khoản.

Nếu hệ thống bỏ qua bước kiểm tra này, nhiều rủi ro sẽ phát sinh:

* Người dùng đăng ký xong nhưng không đăng nhập được.
* Gia tăng yêu cầu hỗ trợ quên mật khẩu.
* Trải nghiệm người dùng kém.
* Làm giảm độ tin cậy của hệ thống.

Vì vậy, việc xác thực hai trường mật khẩu phải khớp nhau là yêu cầu bắt buộc trong hệ thống production.

---

## 2. Phân tích Input / Output (I/O Analysis)

| Thành phần    | Chi tiết                                         |
| ------------- | ------------------------------------------------ |
| Input         | `RegisterRequest` gửi từ client                  |
| Thuộc tính    | `username`, `password`, `confirmPassword`        |
| Output hợp lệ | Dữ liệu sạch, chuyển xuống Service tạo tài khoản |
| Output lỗi    | `400 Bad Request` + thông báo lỗi                |

Ví dụ lỗi:

```json
{
  "message": "Mật khẩu xác nhận không khớp"
}
```

---

## 3. Mô hình DTO đầu vào

```java
public class RegisterRequest {
    private String username;
    private String password;
    private String confirmPassword;
}
```

---

## 4. Bản chất bài toán kỹ thuật

Đây là dạng **Cross-field Validation** – tức là validation cần so sánh nhiều thuộc tính trong cùng một object.

Ví dụ:

* `password == confirmPassword`
* `startDate < endDate`
* `email == confirmEmail`

Các annotation thông thường như `@NotNull`, `@Size`, `@Email` chỉ xử lý từng field riêng lẻ nên không phù hợp cho bài toán này.

---

## 5. Hai hướng tiếp cận phổ biến

### Giải pháp 1: Xử lý thủ công bằng if-else

```java
@PostMapping("/register")
public ResponseEntity<?> register(@RequestBody RegisterRequest request) {

    if (!request.getPassword().equals(request.getConfirmPassword())) {
        throw new RuntimeException("Mật khẩu xác nhận không khớp");
    }

    userService.register(request);
    return ResponseEntity.ok("Success");
}
```

### Nhược điểm

* Lặp code ở nhiều API.
* Dễ gặp `NullPointerException`.
* Controller bị bẩn do chứa logic validate.
* Khó bảo trì khi thay đổi message hoặc rule.

---

### Giải pháp 2: Class-Level Annotation (Khuyến nghị)

Tạo custom annotation đặt trên class DTO:

```java
@FieldMatch(
    first = "password",
    second = "confirmPassword",
    message = "Mật khẩu xác nhận không khớp"
)
```

---

## 6. DTO chuẩn sau khi áp dụng

```java
@FieldMatch(
    first = "password",
    second = "confirmPassword",
    message = "Mật khẩu xác nhận không khớp"
)
public class RegisterRequest {

    @NotBlank
    private String username;

    @NotBlank
    private String password;

    @NotBlank
    private String confirmPassword;
}
```

---

## 7. Luồng hoạt động Validation

```mermaid
graph TD
A[Client gửi request] --> B[Bean Validation chạy]
B --> C[Đọc password]
C --> D[Đọc confirmPassword]
D --> E{Hai giá trị có khớp?}
E -- Có --> F[Pass validation]
E -- Không --> G[400 Bad Request]
```

---

## 8. Pseudocode Validator

```text
FUNCTION isValid(object):
    password = getField("password")
    confirm = getField("confirmPassword")

    IF password IS NULL OR confirm IS NULL:
        RETURN TRUE

    IF password == confirm:
        RETURN TRUE
    ELSE:
        RETURN FALSE
END FUNCTION
```

Lý do `NULL` trả về `TRUE`: kiểm tra null đã được giao cho `@NotNull` hoặc `@NotBlank`. Validator này chỉ chịu trách nhiệm so khớp hai trường.

---

## 9. So sánh hai giải pháp

| Tiêu chí         | if-else thủ công | Class-Level Annotation |
| ---------------- | ---------------- | ---------------------- |
| Boilerplate Code | Cao              | Thấp                   |
| Tái sử dụng      | Không            | Cao                    |
| Tránh NPE        | Kém              | Tốt                    |
| Controller sạch  | Không            | Có                     |
| Dễ bảo trì       | Kém              | Tốt                    |
| Chuẩn enterprise | Không            | Có                     |

---

## 10. Controller sau khi tối ưu

```java
@PostMapping("/register")
public ResponseEntity<?> register(
        @Valid @RequestBody RegisterRequest request) {

    userService.register(request);
    return ResponseEntity.ok("Đăng ký thành công");
}
```

Controller giờ chỉ còn nhiệm vụ nhận request và điều phối xử lý.

---

## 11. Lợi ích kiến trúc

### Separation of Concerns

* DTO giữ dữ liệu.
* Validator kiểm tra dữ liệu.
* Service xử lý nghiệp vụ.
* Controller điều phối request.

### Reusability cao

Có thể tái sử dụng cho:

* Confirm Email
  n- Change Password
* Reset PIN
* So sánh ngày bắt đầu / kết thúc

### Dễ mở rộng

```java
@FieldMatch(first = "email", second = "confirmEmail")
```

---

## 12. Kết luận kỹ thuật

Đối với mọi bài toán cần so sánh nhiều field trong cùng DTO, giải pháp tối ưu là sử dụng **Custom Class-Level Annotation**.

Giải pháp này mang lại:

* Code sạch.
* Ít lặp lại.
* Dễ test.
* Dễ bảo trì.
* Chuẩn Spring Boot / Jakarta Validation.
* Phù hợp hệ thống enterprise.

---

## 13. Final Verdict

❌ Không nên đặt logic validate bằng `if-else` trong Controller.

✅ Nên đặt logic validate tại tầng Bean Validation thông qua `@FieldMatch`.

---

## 14. Tổng kết cuối cùng

Validation tốt không chỉ là bắt lỗi. Validation tốt là đúng vị trí, đúng tầng kiến trúc, tái sử dụng được và dễ bảo trì trong tương lai.

Với bài toán “Mật khẩu không khớp”, **Class-Level Annotation là lựa chọn chuẩn và tối ưu nhất**.
