package com.example.nto.service;

import com.example.nto.entity.Employee;
import java.util.List;
import java.util.Map;
import java.util.Optional;

public interface EmployeeService {

    boolean validateEmployeeCode(String code);

    Map<String, Object> getEmployeeInfo(String code);

    List<Map<String, Object>> getAllEmployees();

    Optional<Employee> getEmployeeByCode(String code);
}