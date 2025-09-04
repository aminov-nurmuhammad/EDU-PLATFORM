package org.example.entity;

import lombok.*;
import jakarta.persistence.*;
import java.time.Instant;

@Entity
@Table(name = "course_drafts")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CourseDraftSnapshot {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "course_id", nullable = false)
    private Course course;

    @Lob
    @Column(nullable = false)
    private String draftJson;

    @Column(updatable = false)
    private Instant savedAt;

    @PrePersist
    public void prePersist() {
        savedAt = Instant.now();
    }
}