package com.campustech.hub.model;

import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "enrollments",
        uniqueConstraints = @UniqueConstraint(
                name = "uk_enrollment_user_workshop",
                columnNames = {"user_id", "workshop_id"}))
public class Enrollment {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    @Column(nullable = false)
    private LocalDateTime enrolledAt;

    public Enrollment() {}

    public Enrollment(User user, Workshop workshop) {
        this.user = user;
        this.workshop = workshop;
        this.enrolledAt = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public User getUser() { return user; }
    public Workshop getWorkshop() { return workshop; }
    public LocalDateTime getEnrolledAt() { return enrolledAt; }
}
