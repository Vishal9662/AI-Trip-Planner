package com.example.itinerary.service;

import com.example.itinerary.dto.ItineraryResponse;
import com.example.itinerary.entity.ItineraryVersion;
import com.example.itinerary.entity.Trip;
import com.example.itinerary.repository.ItineraryVersionRepository;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.github.fge.jsonpatch.JsonPatch;
import com.github.fge.jsonpatch.JsonPatchException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.io.IOException;
import java.util.List;

@Service
public class ItineraryService {

    private final ItineraryVersionRepository itineraryVersionRepository;
    private final ObjectMapper objectMapper;

    public ItineraryService(ItineraryVersionRepository itineraryVersionRepository,
                            ObjectMapper objectMapper) {
        this.itineraryVersionRepository = itineraryVersionRepository;
        this.objectMapper = objectMapper;
    }

    @Transactional(readOnly = true)
    public ItineraryResponse getLatestItinerary(Trip trip) {
        return itineraryVersionRepository.findFirstByTripOrderByVersionNumberDesc(trip)
                .map(iv -> new ItineraryResponse(iv.getVersionNumber(), iv.getItineraryJson()))
                .orElse(null);
    }

    @Transactional
    public ItineraryResponse applyPatch(Trip trip, int baseVersion, String patchJson, String reason)
            throws IOException, JsonPatchException {

        ItineraryVersion current = itineraryVersionRepository
                .findFirstByTripOrderByVersionNumberDesc(trip)
                .orElseThrow(() -> new IllegalStateException("No itinerary to modify"));

        if (current.getVersionNumber() != baseVersion) {
            throw new IllegalStateException("Version conflict");
        }

        JsonNode currentNode = objectMapper.readTree(current.getItineraryJson());
        JsonPatch patch = objectMapper.readValue(patchJson, JsonPatch.class);
        JsonNode updatedNode = patch.apply(currentNode);

        ItineraryVersion next = new ItineraryVersion();
        next.setTrip(trip);
        next.setVersionNumber(current.getVersionNumber() + 1);
        next.setCreatedBy("USER");
        next.setSource(reason != null ? reason : "MODIFY");
        next.setItineraryJson(objectMapper.writeValueAsString(updatedNode));

        itineraryVersionRepository.save(next);

        return new ItineraryResponse(next.getVersionNumber(), next.getItineraryJson());
    }

    @Transactional
    public ItineraryResponse saveGeneratedItinerary(Trip trip, String itineraryJson, String source) {
        List<ItineraryVersion> versions = itineraryVersionRepository.findByTripOrderByVersionNumberDesc(trip);
        int nextVersion = versions.isEmpty() ? 1 : versions.get(0).getVersionNumber() + 1;

        ItineraryVersion iv = new ItineraryVersion();
        iv.setTrip(trip);
        iv.setVersionNumber(nextVersion);
        iv.setCreatedBy("AI");
        iv.setSource(source);
        iv.setItineraryJson(itineraryJson);

        itineraryVersionRepository.save(iv);
        return new ItineraryResponse(iv.getVersionNumber(), iv.getItineraryJson());
    }
}

