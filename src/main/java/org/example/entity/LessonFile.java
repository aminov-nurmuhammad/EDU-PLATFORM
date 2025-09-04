package org.example.entity;

import lombok.*;
import jakarta.persistence.*;

@Entity
@Table(name = "lesson_files")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class LessonFile {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private String url;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "lesson_id", nullable = false)
    private Lesson lesson;
}