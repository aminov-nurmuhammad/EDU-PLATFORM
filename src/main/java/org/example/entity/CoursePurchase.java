package org.example.entity;

import lombok.*;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "course_purchases")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CoursePurchase {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "buyer_id", nullable = false)
    private User buyer;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Column(nullable = false)
    private BigDecimal price;

    @Column(updatable = false)
    private Instant purchasedAt;

    private Long teacherSnapshotId;
    private String teacherSnapshotName;
    private String transactionId;
    private Instant purchaseDate;

    @PrePersist
    public void prePersist() {
        purchasedAt = Instant.now();
    }
}