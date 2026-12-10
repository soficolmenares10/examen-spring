package com.campustech.hub.controller;

import jakarta.persistence.*;
import org.hibernate.annotations.Audited;

@Entity
@Audited.Table(name = "workshop_ratings")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder

public class WorkshopRating {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private Integer score;

    @Column(length = 200)
    private String comment;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private User user;
}
