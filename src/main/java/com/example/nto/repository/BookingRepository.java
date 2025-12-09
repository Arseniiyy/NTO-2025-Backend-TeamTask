package com.example.nto.repository;

import com.example.nto.entity.Booking;
import com.example.nto.entity.Employee;
import com.example.nto.entity.Place;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BookingRepository extends JpaRepository<Booking, Long> {


    List<Booking> findByEmployee(Employee employee);
    Optional<Booking> findByEmployeeAndDate(Employee employee, LocalDate date);
    Optional<Booking> findByPlaceAndDate(Place place, LocalDate date);
    List<Booking> findByDateBetween(LocalDate startDate, LocalDate endDate);

    @Query("SELECT b FROM Booking b WHERE b.date >= :date")
    List<Booking> findFutureBookings(@Param("date") LocalDate date);


    @Query("SELECT b FROM Booking b JOIN FETCH b.employee JOIN FETCH b.place WHERE b.employee.id = :employeeId")
    List<Booking> findByEmployeeId(@Param("employeeId") Long employeeId);
}