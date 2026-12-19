package com.example.itinerary.service;

import com.example.itinerary.entity.ItineraryVersion;

public class AiModificationResult {

    private final String replyText;
    private final ItineraryVersion updatedItineraryVersion;

    public AiModificationResult(String replyText, ItineraryVersion updatedItineraryVersion) {
        this.replyText = replyText;
        this.updatedItineraryVersion = updatedItineraryVersion;
    }

    public String getReplyText() {
        return replyText;
    }

    public ItineraryVersion getUpdatedItineraryVersion() {
        return updatedItineraryVersion;
    }
}

