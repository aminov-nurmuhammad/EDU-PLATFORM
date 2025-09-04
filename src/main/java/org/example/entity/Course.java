package org.example.entity;

import lombok.*;
import jakarta.persistence.*;
import org.example.entity.enums.CourseStatus;
import org.example.entity.enums.CourseType;
import org.example.entity.enums.Language;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.*;

@Entity
@Table(name = "courses")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Course {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "teacher_id", nullable = false)
    private TeacherProfile teacher;

    @Column(nullable = false)
    private String title;

    @ManyToMany
    @JoinTable(name = "course_subcategories",
            joinColumns = @JoinColumn(name = "course_id"),
            inverseJoinColumns = @JoinColumn(name = "subcategory_id"))
    @Builder.Default
    private Set<SubCategory> subCategories = new HashSet<>();

    private String imageUrl;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CourseType type;

    @Column(nullable = false)
    @Builder.Default
    private BigDecimal price = BigDecimal.ZERO;

    @Lob
    private String description;

    @ElementCollection
    @CollectionTable(name = "course_hashtags", joinColumns = @JoinColumn(name = "course_id"))
    @Column(name = "tag")
    @Builder.Default
    private List<String> hashtags = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private Language language;

    @Column(nullable = false)
    @Builder.Default
    private Long views = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Double averageRating = 0.0;

    @Column(nullable = false)
    @Builder.Default
    private Long ratingCount = 0L;

    @Column(nullable = false)
    @Builder.Default
    private Long salesCount = 0L;

    private String adminRejectionReason;

    @ElementCollection
    @CollectionTable(name = "course_whats_you_get", joinColumns = @JoinColumn(name = "course_id"))
    @Column(name = "item")
    @Builder.Default
    private List<String> whatsYouGet = new ArrayList<>();

    @ElementCollection
    @CollectionTable(name = "course_for_whom", joinColumns = @JoinColumn(name = "course_id"))
    @Column(name = "item")
    @Builder.Default
    private List<String> forWhom = new ArrayList<>();

    @OneToMany(mappedBy = "course", cascade = CascadeType.ALL, orphanRemoval = true)
    @OrderBy("orderIndex ASC")
    @Builder.Default
    private List<Module> modules = new ArrayList<>();

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private CourseStatus status;

    @Column(nullable = false)
    @Builder.Default
    private boolean published = false;

    private Instant requestedForReviewAt;
    private Instant approvedAt;

    @Column(updatable = false)
    private Instant createdAt;

    private Instant updatedAt;

    @PrePersist
    public void prePersist() {
        createdAt = Instant.now();
        updatedAt = createdAt;
    }

    @PreUpdate
    public void preUpdate() {
        updatedAt = Instant.now();
    }

    public void addModule(Module module) {
        module.setCourse(this);
        module.setOrderIndex(modules.size() + 1);
        modules.add(module);
    }

    public void removeModule(Module module) {
        modules.remove(module);
        reindexModules();
    }

    public void reindexModules() {
        for (int i = 0; i < modules.size(); i++) {
            modules.get(i).setOrderIndex(i + 1);
        }
    }
}