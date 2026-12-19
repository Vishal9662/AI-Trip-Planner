package com.example.itinerary.repository;

import com.example.itinerary.entity.ItineraryVersion;
import com.example.itinerary.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface ItineraryVersionRepository extends JpaRepository<ItineraryVersion, UUID> {

    List<ItineraryVersion> findByTripOrderByVersionNumberDesc(Trip trip);

    Optional<ItineraryVersion> findFirstByTripOrderByVersionNumberDesc(Trip trip);
}

