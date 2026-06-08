package com.example.b5.controller;

import com.example.b5.dto.BookingRequest;
import com.example.b5.service.BookingService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/concert/bookings")
@RequiredArgsConstructor
public class BookingController {

    private final BookingService bookingService;

    @PostMapping("/checkout")
    public ResponseEntity<?> checkout(@RequestBody BookingRequest request) {
        return ResponseEntity.ok(bookingService.checkout(request));
    }
}