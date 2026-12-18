package org.example.backend.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.example.backend.dto.BookingRequest;
import org.example.backend.dto.BookingResponse;
import org.example.backend.service.BookingService;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/student/bookings")
@RequiredArgsConstructor
public class StudentBookingController {

    private final BookingService bookingService;

    @GetMapping
    public List<BookingResponse> getMyBookings(@AuthenticationPrincipal UserDetails principal) {
        return bookingService.getMyBookings(principal.getUsername());
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public BookingResponse book(@AuthenticationPrincipal UserDetails principal,
                                @Valid @RequestBody BookingRequest request) {
        return bookingService.book(principal.getUsername(), request);
    }

    @PostMapping("/{id}/cancel")
    public BookingResponse cancel(@AuthenticationPrincipal UserDetails principal, @PathVariable String id) {
        return bookingService.cancel(principal.getUsername(), id);
    }
}