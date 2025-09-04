package org.example.entity;

import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "payout_cards")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayoutCard {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String cardHolderName;

    @Column(nullable = false)
    private String maskedCardNumber;

    @Column(nullable = false)
    private String expiry;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}