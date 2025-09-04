package org.example.entity;

import lombok.*;
import jakarta.persistence.*;
import org.example.entity.enums.AdminActionType;

import java.time.Instant;

@Entity
@Table(name = "admin_actions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AdminAction {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "admin_id", nullable = false)
    private User admin;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AdminActionType type;

    @Column(nullable = false)
    private String targetEntity;

    private Long targetId;

    @Lob
    private String reason;

    @Column(updatable = false)
    private Instant createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = Instant.now();
    }
}