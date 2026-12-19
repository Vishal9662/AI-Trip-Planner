package com.example.itinerary.service;

import com.example.itinerary.entity.ItineraryVersion;
import com.example.itinerary.entity.Trip;


public interface AiModificationAgent {

    AiModificationResult modifyItinerary(Trip trip, ItineraryVersion current, String userCommand);
}

