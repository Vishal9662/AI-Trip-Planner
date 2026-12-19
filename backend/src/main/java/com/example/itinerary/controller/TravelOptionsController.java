package com.example.itinerary.controller;

import com.example.itinerary.dto.TravelSuggestionsResponse;
import com.example.itinerary.entity.Trip;
import com.example.itinerary.service.TravelDataService;
import com.example.itinerary.service.TripService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.UUID;

/**
 * REST API for real-time travel options (flights, trains, buses, hotels).
 */
@RestController
@RequestMapping("/api/v1")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class TravelOptionsController {

    private final TravelDataService travelDataService;
    private final TripService tripService;

    /**
     * Get travel suggestions for an existing trip (uses trip's source, destination, dates, travelers).
     */
    @GetMapping("/trips/{tripId}/travel-options")
    public ResponseEntity<TravelSuggestionsResponse> getTravelOptionsForTrip(@PathVariable UUID tripId) {
        Trip trip = tripService.getTripEntity(tripId);
        int travelers = trip.getTravelerCount() != null ? trip.getTravelerCount() : 1;
        TravelSuggestionsResponse response = travelDataService.getSuggestions(
                trip.getFromLocationText(),
                trip.getDestinationText(),
                trip.getStartDate(),
                trip.getEndDate(),
                travelers);
        return ResponseEntity.ok(response);
    }

    /**
     * Get travel suggestions by query parameters (ad-hoc search).
     */
    @GetMapping("/travel-options")
    public ResponseEntity<TravelSuggestionsResponse> getTravelOptions(
            @RequestParam String from,
            @RequestParam String to,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date,
            @RequestParam(defaultValue = "1") int travelers) {
        TravelSuggestionsResponse response = travelDataService.getSuggestions(from, to, date, travelers);
        return ResponseEntity.ok(response);
    }
}
