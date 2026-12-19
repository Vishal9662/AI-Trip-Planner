package com.example.itinerary.dto;

public class ChatResponse {

    private String reply;
    private int itineraryVersion;
    private String itineraryJson;

    public String getReply() {
        return reply;
    }

    public void setReply(String reply) {
        this.reply = reply;
    }

    public int getItineraryVersion() {
        return itineraryVersion;
    }

    public void setItineraryVersion(int itineraryVersion) {
        this.itineraryVersion = itineraryVersion;
    }

    public String getItineraryJson() {
        return itineraryJson;
    }

    public void setItineraryJson(String itineraryJson) {
        this.itineraryJson = itineraryJson;
    }
}

