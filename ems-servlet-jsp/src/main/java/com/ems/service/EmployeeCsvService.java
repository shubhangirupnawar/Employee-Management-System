package com.ems.service;

import com.ems.model.Employee;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Demonstrates Java File/Stream Read &amp; Write using BufferedReader / BufferedWriter
 * and StringBuilder (addressing String immutability in loops).
 */
public class EmployeeCsvService {

    private static final String HEADER = "name,email,phone,salary,department,status";

    public void exportCsv(List<Employee> employees, Writer target) throws IOException {
        BufferedWriter writer = new BufferedWriter(target);
        writer.write(HEADER);
        writer.newLine();
        for (Employee emp : employees) {
            StringBuilder row = new StringBuilder();
            row.append(escapeCsv(emp.getName())).append(',')
               .append(escapeCsv(emp.getEmail())).append(',')
               .append(escapeCsv(emp.getPhone() == null ? "" : emp.getPhone())).append(',')
               .append(emp.getSalary() == null ? "0" : emp.getSalary().toPlainString()).append(',')
               .append(escapeCsv(emp.getDepartmentName() == null ? "" : emp.getDepartmentName())).append(',')
               .append(escapeCsv(emp.getStatus() == null ? "ACTIVE" : emp.getStatus()));
            writer.write(row.toString());
            writer.newLine();
        }
        writer.flush();
    }

    public List<Employee> parseCsv(Reader source, Map<String, Integer> deptNameToId) throws IOException {
        List<Employee> imported = new ArrayList<>();
        BufferedReader reader = new BufferedReader(source);
        String line;
        boolean firstLine = true;
        while ((line = reader.readLine()) != null) {
            if (firstLine) {
                firstLine = false;
                if (line.trim().toLowerCase().startsWith("name,email")) {
                    continue;
                }
            }
            if (line.isBlank()) {
                continue;
            }
            String[] cols = line.split(",", -1);
            if (cols.length < 5) {
                continue;
            }
            Employee emp = new Employee();
            emp.setName(cols[0].trim());
            emp.setEmail(cols[1].trim());
            emp.setPhone(cols[2].trim());
            emp.setSalary(new BigDecimal(cols[3].trim()));
            String deptName = cols[4].trim();
            Integer deptId = deptNameToId.get(deptName.toLowerCase());
            if (deptId == null) {
                throw new IllegalArgumentException("Unknown department in CSV: " + deptName);
            }
            emp.setDeptId(deptId);
            emp.setStatus(cols.length >= 6 && !cols[5].isBlank() ? cols[5].trim() : "ACTIVE");
            imported.add(emp);
        }
        return imported;
    }

    private static String escapeCsv(String value) {
        if (value == null) {
            return "";
        }
        if (value.contains(",") || value.contains("\"")) {
            return "\"" + value.replace("\"", "\"\"") + "\"";
        }
        return value;
    }
}
