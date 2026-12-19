package com.example.itinerary.controller;

import com.example.itinerary.dto.GenerateItineraryWithSelectionRequest;
import com.example.itinerary.dto.ItineraryResponse;
import com.example.itinerary.dto.ModifyItineraryRequest;
import com.example.itinerary.entity.Trip;
import com.example.itinerary.service.ItineraryGenerationService;
import com.example.itinerary.service.ItineraryService;
import com.example.itinerary.service.TripService;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.github.fge.jsonpatch.JsonPatchException;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import reactor.core.publisher.Mono;

import java.io.IOException;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/trips")
@CrossOrigin(origins = "*")
public class ItineraryController {

    private final TripService tripService;
    private final ItineraryService itineraryService;
    private final ItineraryGenerationService itineraryGenerationService;

    public ItineraryController(TripService tripService,
                               ItineraryService itineraryService,
                               ItineraryGenerationService itineraryGenerationService) {
        this.tripService = tripService;
        this.itineraryService = itineraryService;
        this.itineraryGenerationService = itineraryGenerationService;
    }

    @PostMapping("/{tripId}/generate")
    public Mono<ResponseEntity<ItineraryResponse>> generate(@PathVariable UUID tripId)
            throws JsonProcessingException {

        Trip trip = tripService.getTripEntity(tripId);
        return itineraryGenerationService.generateItinerary(trip)
                .map(ResponseEntity::ok);
    }

    @PostMapping("/{tripId}/generate/with-selection")
    public Mono<ResponseEntity<ItineraryResponse>> generateWithSelection(@PathVariable UUID tripId,
                                                                         @RequestBody GenerateItineraryWithSelectionRequest request)
            throws JsonProcessingException {

        Trip trip = tripService.getTripEntity(tripId);
        return itineraryGenerationService
                .generateItinerary(trip, request.getTransport(), request.getHotel())
                .map(ResponseEntity::ok);
    }

    @GetMapping("/{tripId}/itinerary")
    public ResponseEntity<ItineraryResponse> getLatest(@PathVariable UUID tripId) {
        Trip trip = tripService.getTripEntity(tripId);
        ItineraryResponse res = itineraryService.getLatestItinerary(trip);
        return ResponseEntity.ok(res);
    }

    @PutMapping("/{tripId}/itinerary")
    public ResponseEntity<ItineraryResponse> modifyItinerary(@PathVariable UUID tripId,
                                                             @Valid @RequestBody ModifyItineraryRequest request)
            throws IOException, JsonPatchException {
        Trip trip = tripService.getTripEntity(tripId);
        ItineraryResponse res = itineraryService.applyPatch(trip,
                request.getBaseVersion(),
                request.getPatchJson(),
                request.getReason());
        return ResponseEntity.ok(res);
    }
}

