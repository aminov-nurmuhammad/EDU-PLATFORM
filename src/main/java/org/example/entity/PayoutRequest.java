package org.example.entity;

import lombok.*;
import jakarta.persistence.*;
import org.example.entity.enums.TransactionStatus;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "payout_request")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class PayoutRequest {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "teacher_id", nullable = false)
    private TeacherProfile teacher;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "card_id", nullable = false)
    private PayoutCard payoutCard;

    @Column(nullable = false)
    private BigDecimal amount;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private TransactionStatus status;

    @Column(updatable = false)
    private Instant requestedAt;

    private Instant processedAt;

    @PrePersist
    public void prePersist() {
        requestedAt = Instant.now();
    }
}