package com.ems.api.dto;

import java.math.BigDecimal;

public record EmployeeResponse(
        Integer id,
        String name,
        String email,
        String phone,
        BigDecimal salary,
        Integer departmentId,
        String departmentName,
        String status
) {
}
