package com.example.itinerary.entity;

import jakarta.persistence.*;
import java.time.OffsetDateTime;
import java.util.UUID;

@Entity
@Table(name = "itinerary_version")
public class ItineraryVersion {

    @Id
    @GeneratedValue
    @Column(name = "itinerary_version_id")
    private UUID itineraryVersionId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "trip_id", nullable = false)
    private Trip trip;

    @Column(name = "version_number", nullable = false)
    private Integer versionNumber;

    @Column(name = "created_by", nullable = false)
    private String createdBy;

    @Column(name = "source")
    private String source;

    @Column(name = "summary")
    private String summary;

    @Column(name = "itinerary_json", columnDefinition = "text")
    private String itineraryJson;

    @Column(name = "created_at", nullable = false)
    private OffsetDateTime createdAt;

    @PrePersist
    public void prePersist() {
        createdAt = OffsetDateTime.now();
    }

    public UUID getItineraryVersionId() {
        return itineraryVersionId;
    }

    public void setItineraryVersionId(UUID itineraryVersionId) {
        this.itineraryVersionId = itineraryVersionId;
    }

    public Trip getTrip() {
        return trip;
    }

    public void setTrip(Trip trip) {
        this.trip = trip;
    }

    public Integer getVersionNumber() {
        return versionNumber;
    }

    public void setVersionNumber(Integer versionNumber) {
        this.versionNumber = versionNumber;
    }

    public String getCreatedBy() {
        return createdBy;
    }

    public void setCreatedBy(String createdBy) {
        this.createdBy = createdBy;
    }

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getSummary() {
        return summary;
    }

    public void setSummary(String summary) {
        this.summary = summary;
    }

    public String getItineraryJson() {
        return itineraryJson;
    }

    public void setItineraryJson(String itineraryJson) {
        this.itineraryJson = itineraryJson;
    }

    public OffsetDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(OffsetDateTime createdAt) {
        this.createdAt = createdAt;
    }
}

