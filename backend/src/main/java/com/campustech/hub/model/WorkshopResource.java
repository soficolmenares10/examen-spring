package com.campustech.hub.model;

import jakarta.persistence.*;

@Entity
public class WorkshopResource {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 100)
    private String title;

    @Column(nullable = false, length = 255)
    private String resourceUrl;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "workshop_id", nullable = false)
    private Workshop workshop;

    public WorkshopResource() {
    }

    public WorkshopResource(String title, String resourceUrl, Workshop workshop) {
        this.title = title;
        this.resourceUrl = resourceUrl;
        this.workshop = workshop;
    }

    public String getTitle() {
        return title;
    }

    public String getResourceUrl() {
        return resourceUrl;
    }

    public Workshop getWorkshop() {
        return workshop;
    }

    public Long getId() {
        return id;
    }
}
