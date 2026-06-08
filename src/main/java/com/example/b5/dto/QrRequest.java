package com.example.b5.dto;

import lombok.Builder;
import lombok.Data;

@Data
@Builder
public class QrRequest {
    private Long orderId;
    private String fanEmail;
}