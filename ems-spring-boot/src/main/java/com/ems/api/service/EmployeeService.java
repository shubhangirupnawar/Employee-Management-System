package com.ems.api.service;

import com.ems.api.dto.EmployeeRequest;
import com.ems.api.dto.EmployeeResponse;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

public interface EmployeeService {

    Page<EmployeeResponse> search(String query, Pageable pageable);

    EmployeeResponse getById(Integer id);

    EmployeeResponse create(EmployeeRequest request);

    EmployeeResponse update(Integer id, EmployeeRequest request);

    void delete(Integer id);
}
