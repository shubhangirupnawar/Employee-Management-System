package com.ems.api.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record EmployeeRequest(
        @NotBlank String name,
        @NotBlank @Email String email,
        String phone,
        @NotNull @DecimalMin("0.0") BigDecimal salary,
        @NotNull Integer departmentId,
        String status
) {
}
