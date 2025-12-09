package com.example.nto.controller;

import com.example.nto.service.BookingService;
import com.example.nto.service.EmployeeService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.time.LocalDate;
import java.util.Map;

@RestController
@RequiredArgsConstructor
@RequestMapping("/api")
public class BookingController {

    private final BookingService bookingService;
    private final EmployeeService employeeService;

    @GetMapping("/{code}/auth")
    public ResponseEntity<Map<String, Object>> auth(@PathVariable String code) {
        try {
            boolean isValid = employeeService.validateEmployeeCode(code);
            if (!isValid) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid authorization code"));
            }
            return ResponseEntity.ok(Map.of("success", true, "message", "Authorization successful"));
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "Something went wrong"));
        }
    }

    @GetMapping("/{code}/info")
    public ResponseEntity<?> getEmployeeInfo(@PathVariable String code) {
        try {
            if (!employeeService.validateEmployeeCode(code)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid authorization code"));
            }

            var employeeInfo = employeeService.getEmployeeInfo(code);
            return ResponseEntity.ok(employeeInfo);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "Something went wrong"));
        }
    }

    @GetMapping("/{code}/booking")
    public ResponseEntity<?> getAvailableBookings(@PathVariable String code) {
        try {
            if (!employeeService.validateEmployeeCode(code)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid authorization code"));
            }

            var availableBookings = bookingService.getAvailableBookings();
            return ResponseEntity.ok(availableBookings);
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "Something went wrong"));
        }
    }

    @PostMapping("/{code}/book")
    public ResponseEntity<Map<String, Object>> createBooking(
            @PathVariable String code,
            @RequestBody Map<String, Object> bookingRequest) {
        try {
            if (!employeeService.validateEmployeeCode(code)) {
                return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("success", false, "message", "Invalid authorization code"));
            }

            LocalDate date = LocalDate.parse(bookingRequest.get("date").toString());
            Long placeId = Long.valueOf(bookingRequest.get("placeId").toString());

            var result = bookingService.createBooking(code, date, placeId);

            if (result.isSuccess()) {
                return ResponseEntity.status(HttpStatus.CREATED)
                        .body(Map.of("success", true, "message", "Booking created successfully"));
            } else {
                return ResponseEntity.status(HttpStatus.CONFLICT)
                        .body(Map.of("success", false, "message", result.getMessage()));
            }
        } catch (Exception e) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(Map.of("success", false, "message", "Something went wrong"));
        }
    }
}