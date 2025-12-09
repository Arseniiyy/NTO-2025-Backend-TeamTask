package com.example.nto.service;

import com.example.nto.entity.Booking;
import java.time.LocalDate;
import java.util.List;
import java.util.Map;

public interface BookingService {

    Map<String, List<Map<String, Object>>> getAvailableBookings();

    BookingResult createBooking(String employeeCode, LocalDate date, Long placeId);

    List<Booking> getEmployeeBookings(String employeeCode);

    class BookingResult {
        private boolean success;
        private String message;

        public BookingResult(boolean success, String message) {
            this.success = success;
            this.message = message;
        }

        public boolean isSuccess() {
            return success;
        }

        public String getMessage() {
            return message;
        }
    }
}