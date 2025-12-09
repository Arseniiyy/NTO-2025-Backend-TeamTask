package com.example.nto.service.impl;

import com.example.nto.entity.Booking;
import com.example.nto.entity.Employee;
import com.example.nto.repository.BookingRepository;
import com.example.nto.repository.EmployeeRepository;
import com.example.nto.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EmployeeServiceImpl implements EmployeeService {

    private final EmployeeRepository employeeRepository;
    private final BookingRepository bookingRepository;

    @Override
    public boolean validateEmployeeCode(String code) {
        return employeeRepository.findByCode(code).isPresent();
    }

    @Override
    public Map<String, Object> getEmployeeInfo(String code) {
        Employee employee = employeeRepository.findByCode(code)
                .orElseThrow(() -> new RuntimeException("Employee not found"));

        List<Booking> bookings = bookingRepository.findByEmployeeId(employee.getId());

        Map<String, Object> result = new HashMap<>();
        result.put("name", employee.getName());
        result.put("photoUrl", employee.getPhotoUrl());

        Map<String, Map<String, Object>> bookingMap = new TreeMap<>();

        for (Booking booking : bookings) {
            String dateStr = booking.getDate().toString();
            Map<String, Object> bookingInfo = new HashMap<>();
            bookingInfo.put("id", booking.getId());
            bookingInfo.put("place", booking.getPlace().getPlaceName());
            bookingMap.put(dateStr, bookingInfo);
        }

        result.put("booking", bookingMap);
        return result;
    }

    @Override
    public List<Map<String, Object>> getAllEmployees() {
        return employeeRepository.findAll().stream()
                .map(employee -> {
                    Map<String, Object> empMap = new HashMap<>();
                    empMap.put("id", employee.getId());
                    empMap.put("name", employee.getName());
                    empMap.put("code", employee.getCode());
                    empMap.put("photoUrl", employee.getPhotoUrl());
                    return empMap;
                })
                .collect(Collectors.toList());
    }

    @Override
    public Optional<Employee> getEmployeeByCode(String code) {
        return employeeRepository.findByCode(code);
    }
}