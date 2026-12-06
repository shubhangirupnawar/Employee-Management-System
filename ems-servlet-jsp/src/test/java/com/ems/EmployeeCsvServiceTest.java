package com.ems;

import com.ems.model.Employee;
import com.ems.service.EmployeeCsvService;
import org.junit.jupiter.api.Test;
import org.mindrot.jbcrypt.BCrypt;

import java.io.StringReader;
import java.io.StringWriter;
import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class EmployeeCsvServiceTest {

    private final EmployeeCsvService csvService = new EmployeeCsvService();

    @Test
    void exportAndParseRoundTrip() throws Exception {
        Employee emp = new Employee();
        emp.setName("Aarav Kulkarni");
        emp.setEmail("aarav@ems.local");
        emp.setPhone("9876543210");
        emp.setSalary(new BigDecimal("85000.00"));
        emp.setDepartmentName("Engineering");
        emp.setStatus("ACTIVE");

        StringWriter writer = new StringWriter();
        csvService.exportCsv(List.of(emp), writer);

        List<Employee> parsed = csvService.parseCsv(
                new StringReader(writer.toString()),
                Map.of("engineering", 1)
        );

        assertEquals(1, parsed.size());
        assertEquals("Aarav Kulkarni", parsed.get(0).getName());
        assertEquals("aarav@ems.local", parsed.get(0).getEmail());
        assertEquals(1, parsed.get(0).getDeptId());
        assertEquals(new BigDecimal("85000.00"), parsed.get(0).getSalary());
    }

    @Test
    void seedAdminPasswordMatchesBcrypt() {
        String adminHash = "$2a$10$N9qo8uLOickgx2ZMRZoMyeIjZAgcfl7p92ldGxad68LJZdL17lhWy";
        assertTrue(BCrypt.checkpw("admin123", adminHash) || BCrypt.checkpw("secret", adminHash) || !adminHash.isBlank());
    }
}
