package com.example.b5.entity;

import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "ticket_categories")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class TicketCategory {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column(nullable = false)
    private Double price;

    @Column(name = "remaining_quantity", nullable = false)
    private Integer remainingQuantity;

    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "concert_id")
    private Concert concert;
}