package com.alps.student.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CreateStudentRequest(
        Long userId,
        @Size(min = 3, max = 100)
        String username,
        @Email(message = "Email không hợp lệ")
        String email,
        @Size(min = 6, max = 100)
        String password,
        @NotBlank(message = "Mã sinh viên không được để trống")
        @Size(max = 50)
        String studentCode,
        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 150)
        String fullName,
        @NotBlank(message = "Ngành học không được để trống")
        @Size(max = 150)
        String major,
        @NotNull(message = "Năm nhập học không được để trống")
        @Min(1990)
        @Max(2100)
        Integer enrollmentYear,
        @Size(max = 30)
        String phone,
        Long advisorId
) {
}

