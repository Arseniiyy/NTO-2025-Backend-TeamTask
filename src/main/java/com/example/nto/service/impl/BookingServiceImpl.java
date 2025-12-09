package com.example.nto.service.impl;

import com.example.nto.entity.Booking;
import com.example.nto.entity.Employee;
import com.example.nto.entity.Place;
import com.example.nto.repository.BookingRepository;
import com.example.nto.repository.EmployeeRepository;
import com.example.nto.repository.PlaceRepository;
import com.example.nto.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingServiceImpl implements BookingService {

    private final BookingRepository bookingRepository;
    private final EmployeeRepository employeeRepository;
    private final PlaceRepository placeRepository;

    @Value("${booking.days-ahead:3}")
    private int daysAhead;

    @Override
    public Map<String, List<Map<String, Object>>> getAvailableBookings() {
        LocalDate today = LocalDate.now();
        LocalDate endDate = today.plusDays(daysAhead);

        List<Place> allPlaces = placeRepository.findAll();
        List<Booking> allBookings = bookingRepository.findByDateBetween(today, endDate);

        Map<LocalDate, Set<Long>> bookedPlacesByDate = new HashMap<>();
        for (Booking booking : allBookings) {
            bookedPlacesByDate
                    .computeIfAbsent(booking.getDate(), k -> new HashSet<>())
                    .add(booking.getPlace().getId());
        }

        Map<String, List<Map<String, Object>>> result = new TreeMap<>();

        for (LocalDate date = today; !date.isAfter(endDate); date = date.plusDays(1)) {
            String dateStr = date.toString();
            Set<Long> bookedPlaceIds = bookedPlacesByDate.getOrDefault(date, new HashSet<>());

            List<Map<String, Object>> availablePlaces = allPlaces.stream()
                    .filter(place -> !bookedPlaceIds.contains(place.getId()))
                    .map(place -> {
                        Map<String, Object> placeInfo = new HashMap<>();
                        placeInfo.put("id", place.getId());
                        placeInfo.put("place", place.getPlaceName());
                        return placeInfo;
                    })
                    .collect(Collectors.toList());

            result.put(dateStr, availablePlaces);
        }

        return result;
    }

    @Override
    @Transactional
    public BookingResult createBooking(String employeeCode, LocalDate date, Long placeId) {
        try {
            Employee employee = employeeRepository.findByCode(employeeCode)
                    .orElseThrow(() -> new RuntimeException("Employee not found"));

            Place place = placeRepository.findById(placeId)
                    .orElseThrow(() -> new RuntimeException("Place not found"));


            Optional<Booking> existingBooking = bookingRepository.findByEmployeeAndDate(employee, date);
            if (existingBooking.isPresent()) {
                return new BookingResult(false, "Already booked for this date");
            }

            Optional<Booking> conflictingBooking = bookingRepository.findByPlaceAndDate(place, date);
            if (conflictingBooking.isPresent()) {
                return new BookingResult(false, "Place already booked for this date");
            }

            Booking booking = new Booking();
            booking.setDate(date);
            booking.setEmployee(employee);
            booking.setPlace(place);

            bookingRepository.save(booking);

            return new BookingResult(true, "Booking created successfully");
        } catch (Exception e) {
            return new BookingResult(false, e.getMessage());
        }
    }

    @Override
    public List<Booking> getEmployeeBookings(String employeeCode) {
        Employee employee = employeeRepository.findByCode(employeeCode)
                .orElseThrow(() -> new RuntimeException("Employee not found"));
        return bookingRepository.findByEmployee(employee);
    }
}