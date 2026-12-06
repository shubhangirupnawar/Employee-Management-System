package com.ems.api.service.impl;

import com.ems.api.dto.EmployeeRequest;
import com.ems.api.dto.EmployeeResponse;
import com.ems.api.entity.Department;
import com.ems.api.entity.Employee;
import com.ems.api.exception.ResourceNotFoundException;
import com.ems.api.repository.DepartmentRepository;
import com.ems.api.repository.EmployeeRepository;
import com.ems.api.service.EmployeeService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final DepartmentRepository departmentRepository;

    public EmployeeServiceImpl(EmployeeRepository employeeRepository, DepartmentRepository departmentRepository) {
        this.employeeRepository = employeeRepository;
        this.departmentRepository = departmentRepository;
    }

    @Override
    @Transactional(readOnly = true)
    public Page<EmployeeResponse> search(String query, Pageable pageable) {
        String keyword = query == null ? "" : query.trim();
        return employeeRepository.search(keyword, pageable).map(this::toResponse);
    }

    @Override
    @Transactional(readOnly = true)
    public EmployeeResponse getById(Integer id) {
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
        return toResponse(emp);
    }

    @Override
    @Transactional
    public EmployeeResponse create(EmployeeRequest request) {
        Department dept = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + request.departmentId()));

        Employee emp = new Employee();
        applyRequest(emp, request, dept);
        return toResponse(employeeRepository.save(emp));
    }

    @Override
    @Transactional
    public EmployeeResponse update(Integer id, EmployeeRequest request) {
        Employee emp = employeeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Employee not found: " + id));
        Department dept = departmentRepository.findById(request.departmentId())
                .orElseThrow(() -> new ResourceNotFoundException("Department not found: " + request.departmentId()));

        applyRequest(emp, request, dept);
        return toResponse(employeeRepository.save(emp));
    }

    @Override
    @Transactional
    public void delete(Integer id) {
        if (!employeeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Employee not found: " + id);
        }
        employeeRepository.deleteById(id);
    }

    private void applyRequest(Employee emp, EmployeeRequest req, Department dept) {
        emp.setName(req.name().trim());
        emp.setEmail(req.email().trim());
        emp.setPhone(req.phone() == null ? null : req.phone().trim());
        emp.setSalary(req.salary());
        emp.setDepartment(dept);
        emp.setStatus(req.status() == null || req.status().isBlank() ? "ACTIVE" : req.status().trim());
    }

    private EmployeeResponse toResponse(Employee emp) {
        return new EmployeeResponse(
                emp.getId(),
                emp.getName(),
                emp.getEmail(),
                emp.getPhone(),
                emp.getSalary(),
                emp.getDepartment().getId(),
                emp.getDepartment().getName(),
                emp.getStatus()
        );
    }
}
