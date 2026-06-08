package com.example.b5.service;

import com.example.b5.client.QrGeneratorClient;
import com.example.b5.dto.BookingRequest;
import com.example.b5.dto.QrRequest;
import com.example.b5.dto.QrResponse;
import com.example.b5.entity.BookingItem;
import com.example.b5.entity.BookingOrder;
import com.example.b5.entity.FanAccount;
import com.example.b5.entity.TicketCategory;
import com.example.b5.repository.BookingOrderRepository;
import com.example.b5.repository.FanAccountRepository;
import com.example.b5.repository.TicketCategoryRepository;
import feign.FeignException;
import lombok.RequiredArgsConstructor;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class BookingService {

    private final TicketCategoryRepository ticketCategoryRepository;
    private final BookingOrderRepository bookingOrderRepository;
    private final FanAccountRepository fanAccountRepository;
    private final QrGeneratorClient qrGeneratorClient;

    @Transactional
    public BookingOrder checkout(BookingRequest request) {
        String email = SecurityContextHolder.getContext().getAuthentication().getName();
        FanAccount fan = fanAccountRepository.findByEmail(email)
                .orElseThrow(() -> new RuntimeException("Khong tim thay Fan"));

        BookingOrder order = BookingOrder.builder()
                .fan(fan)
                .status("PENDING_QR")
                .build();
        BookingOrder savedOrder = bookingOrderRepository.save(order);

        List<BookingItem> items = request.getItems().stream()
                .map(reqItem -> {
                    TicketCategory ticket = ticketCategoryRepository.findById(reqItem.getTicketCategoryId())
                            .orElseThrow(() -> new RuntimeException("Ve khong ton tai"));

                    if (ticket.getRemainingQuantity() < reqItem.getQuantity()) {
                        throw new RuntimeException("Khong du ve " + ticket.getName());
                    }

                    ticket.setRemainingQuantity(ticket.getRemainingQuantity() - reqItem.getQuantity());
                    ticketCategoryRepository.save(ticket);

                    return BookingItem.builder()
                            .order(savedOrder)
                            .ticketCategory(ticket)
                            .quantity(reqItem.getQuantity())
                            .subTotal(reqItem.getQuantity() * ticket.getPrice())
                            .build();
                })
                .collect(Collectors.toList());

        double totalAmount = items.stream()
                .mapToDouble(BookingItem::getSubTotal)
                .sum();

        savedOrder.setItems(items);
        savedOrder.setTotalAmount(totalAmount);

        try {
            QrRequest qrRequest = QrRequest.builder()
                    .orderId(savedOrder.getId())
                    .fanEmail(email)
                    .build();
            QrResponse qrResponse = qrGeneratorClient.generateQrCode(qrRequest);

            if (qrResponse != null && qrResponse.getQrCodeUrl() != null) {
                savedOrder.setQrCodeUrl(qrResponse.getQrCodeUrl());
                savedOrder.setStatus("SUCCESS");
            }
        } catch (FeignException e) {
            System.err.println("QR Service Error, Order Saved as PENDING_QR: " + e.getMessage());
            savedOrder.setQrCodeUrl(null);
            savedOrder.setStatus("PENDING_QR");
        } catch (Exception e) {
            System.err.println("Unexpected Error when calling QR Service: " + e.getMessage());
            savedOrder.setQrCodeUrl(null);
            savedOrder.setStatus("PENDING_QR");
        }

        return bookingOrderRepository.save(savedOrder);
    }
}