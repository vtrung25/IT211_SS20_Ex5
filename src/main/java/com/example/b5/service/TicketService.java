package com.example.b5.service;

import com.example.b5.entity.TicketCategory;
import com.example.b5.repository.TicketCategoryRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class TicketService {

    private final TicketCategoryRepository ticketCategoryRepository;

    public Map<String, List<TicketCategory>> getAvailableTickets() {
        List<TicketCategory> allTickets = ticketCategoryRepository.findAll();

        return allTickets.stream()
                .filter(ticket -> ticket.getRemainingQuantity() > 0)
                .collect(Collectors.groupingBy(ticket -> ticket.getConcert().getName()));
    }
}