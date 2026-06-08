package com.example.b5.controller;

import com.example.b5.service.TicketService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/concert/tickets")
@RequiredArgsConstructor
public class TicketController {

    private final TicketService ticketService;

    @GetMapping("/available")
    public ResponseEntity<?> getAvailableTickets() {
        return ResponseEntity.ok(ticketService.getAvailableTickets());
    }
}