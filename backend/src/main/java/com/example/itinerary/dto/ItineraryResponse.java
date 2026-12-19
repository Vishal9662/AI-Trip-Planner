package com.example.itinerary.dto;

public class ItineraryResponse {

    private int version;
    private String itineraryJson;

    public ItineraryResponse() {
    }

    public ItineraryResponse(int version, String itineraryJson) {
        this.version = version;
        this.itineraryJson = itineraryJson;
    }

    public int getVersion() {
        return version;
    }

    public void setVersion(int version) {
        this.version = version;
    }

    public String getItineraryJson() {
        return itineraryJson;
    }

    public void setItineraryJson(String itineraryJson) {
        this.itineraryJson = itineraryJson;
    }
}

