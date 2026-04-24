package com.epam.booking_service.api;

import com.epam.booking_service.domain.Booking;
import com.epam.booking_service.domain.BookingSearchFilter;
import com.epam.booking_service.domain.BookingService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/bookings")
@Slf4j
public class BookingController {

    private final BookingService bookingService;
    private final BookingKafkaProducer bookingKafkaProducer;

    public BookingController(BookingService bookingService, BookingKafkaProducer bookingKafkaProducer) {
        this.bookingService = bookingService;
        this.bookingKafkaProducer = bookingKafkaProducer;
    }

    @GetMapping("/{id}")
    public ResponseEntity<Booking> getBookingById(
            @PathVariable("id") Long id
    ) {
        log.info("Called getBookingById: id=" + id);
        return ResponseEntity.status(HttpStatus.OK)
                .body(bookingService.getBookingById(id));
    }

    @GetMapping
    public ResponseEntity<List<Booking>> getAllBookings(
            @RequestParam(name = "roomId", required = false) Long roomId,
            @RequestParam(name = "userId", required = false) Long userId,
            @RequestParam(name = "pageSize", required = false) Integer pageSize,
            @RequestParam(name = "pageNumber", required = false) Integer pageNumber
    ) {
        log.info("Called getAllBooking");
        var filter = new BookingSearchFilter(roomId, userId, pageSize, pageNumber);
        return ResponseEntity.ok(bookingService.searchAllByFilter(filter));
    }

    @PostMapping
    public ResponseEntity<Booking> createBooking(
            @RequestBody @Valid Booking bookingToCreate
    ) {
        log.info("Create Booking");
        Booking savedBooking = bookingService.createBooking(bookingToCreate);
        bookingKafkaProducer.sendBookingToKafka(savedBooking);
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(savedBooking);
    }

    @PutMapping("/{id}")
    public ResponseEntity<Booking> updateBooking(
            @PathVariable("id") Long id,
            @RequestBody @Valid Booking BookingToUpdate
    ) {
        log.info("Called updateBooking id={}, BookingToUpdate={}", id, BookingToUpdate);
        var updated = bookingService.updateBooking(id, BookingToUpdate);
        return ResponseEntity.ok(updated);
    }

    @DeleteMapping("/{id}/cancel")
    public ResponseEntity<Void> deleteBooking(
            @PathVariable("id") Long id
    ) {
        log.info("Called deleteBooking id={}", id);
        bookingService.cancelBooking(id);
        return ResponseEntity.ok().build();
    }

    @PostMapping("/{id}/approve")
    public ResponseEntity<Booking> approveBooking(
            @PathVariable("id") Long id
    ) {
        log.info("Called approveBooking: id={}", id);
        var Booking = bookingService.approveBooking(id);
        return ResponseEntity.ok(Booking);
    }
}
