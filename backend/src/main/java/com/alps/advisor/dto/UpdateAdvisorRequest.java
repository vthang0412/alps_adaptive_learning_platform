package com.alps.advisor.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record UpdateAdvisorRequest(
        @NotBlank(message = "Họ tên không được để trống")
        @Size(max = 150)
        String fullName,
        @Size(max = 150)
        String department,
        @Size(max = 30)
        String phone
) {
}

