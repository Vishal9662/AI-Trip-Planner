package com.example.itinerary.controller;

import com.example.itinerary.ai.GroqClient;
import com.example.itinerary.dto.CreateTripRequest;
import com.example.itinerary.dto.TripResponse;
import com.example.itinerary.entity.Trip;
import com.example.itinerary.service.TripService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/trips")
@CrossOrigin(origins = "*")
@RequiredArgsConstructor
public class TripController {

    private final TripService tripService;
    private final GroqClient groqClient;

    @PostMapping
    public ResponseEntity<TripResponse> createTrip(@Valid @RequestBody CreateTripRequest request) {
        TripResponse response = tripService.createTrip(request);
        return ResponseEntity.status(201).body(response);
    }

    @GetMapping("/{tripId}")
    public ResponseEntity<TripResponse> getTrip(@PathVariable UUID tripId) {
        Trip trip = tripService.getTripEntity(tripId);
        TripResponse dto = new TripResponse();
        dto.setTripId(trip.getTripId());
        dto.setFromLocation(trip.getFromLocationText());
        dto.setDestination(trip.getDestinationText());
        dto.setFromDate(trip.getStartDate());
        dto.setToDate(trip.getEndDate());
        dto.setBudgetAmount(trip.getBudgetAmount());
        dto.setBudgetCurrency(trip.getBudgetCurrency());
        dto.setBudgetPreference(trip.getBudgetPreference());
        dto.setTravelerCount(trip.getTravelerCount());
        dto.setTransportPreference(trip.getTransportPreference());
        dto.setAccommodationPreference(trip.getAccommodationPreference());
        dto.setActivityPreference(trip.getActivityPreference());
        dto.setStatus(trip.getStatus());
        return ResponseEntity.ok(dto);
    }

    @GetMapping("/debug/groq")
    public ResponseEntity<String> debugGroq() {
        String prompt = "Return a JSON object: {\"hello\":\"world\"}. No extra text.";
        return groqClient.chatCompletion("llama-3.3-70b-versatile", prompt)
                .map(ResponseEntity::ok)
                .block(); // debug only
    }
}

