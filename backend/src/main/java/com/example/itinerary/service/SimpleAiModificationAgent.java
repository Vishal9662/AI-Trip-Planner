package com.example.itinerary.service;

import com.example.itinerary.entity.ItineraryVersion;
import com.example.itinerary.entity.Trip;
import org.springframework.stereotype.Service;

/**
 * Temporary stub implementation of AiModificationAgent so the application context can start.
 * It does NOT call Groq yet; it just echoes the existing itinerary without changes.
 */
@Service
public class SimpleAiModificationAgent implements AiModificationAgent {

    @Override
    public AiModificationResult modifyItinerary(Trip trip, ItineraryVersion current, String userCommand) {
        // If there is no current itinerary, just return a placeholder response.
        if (current == null) {
            ItineraryVersion emptyVersion = new ItineraryVersion();
            emptyVersion.setTrip(trip);
            emptyVersion.setVersionNumber(1);
            emptyVersion.setCreatedBy("AI");
            emptyVersion.setSource("CHAT_STUB");
            emptyVersion.setItineraryJson("{\"tripId\":\"" + trip.getTripId() + "\",\"version\":1,\"days\":[]}");

            String reply = "I don't have an itinerary to modify yet, so I created an empty one. " +
                    "Generate an itinerary first, then try a modification command.";
            return new AiModificationResult(reply, emptyVersion);
        }

        // For now, just echo the user command and return the same itinerary unchanged.
        String reply = "Stub AI modification agent received your command: \"" + userCommand +
                "\" but is not yet wired to the Groq LLM. " +
                "The itinerary was left unchanged.";

        return new AiModificationResult(reply, current);
    }
}

