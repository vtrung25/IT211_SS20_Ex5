package com.example.b5.dto;

import lombok.Data;
import java.util.List;

@Data
public class BookingRequest {
    private List<Item> items;

    @Data
    public static class Item {
        private Long ticketCategoryId;
        private Integer quantity;
    }
}