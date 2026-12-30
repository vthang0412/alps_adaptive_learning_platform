package com.alps.advisor.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record CreateAdvisorRequest(
        Long userId,
        @Size(min = 3, max = 100)
        String username,
        @Email(message = "Email không hợp lệ")
        String email,
        @Size(min = 6, max = 100)
        String password,
        @NotBlank(message = "Mã cố vấn không được để trống")
        @Size(max = 50)
        String advisorCode,
        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 150)
        String fullName,
        @Size(max = 150)
        String department,
        @Size(max = 30)
        String phone
) {
}

