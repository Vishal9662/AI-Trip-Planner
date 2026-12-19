package com.example.itinerary.service;

import com.example.itinerary.dto.CreateTripRequest;
import com.example.itinerary.dto.TripResponse;
import com.example.itinerary.entity.Trip;
import com.example.itinerary.repository.TripRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
public class TripService {

    private final TripRepository tripRepository;

    public TripService(TripRepository tripRepository) {
        this.tripRepository = tripRepository;
    }

    @Transactional
    public TripResponse createTrip(CreateTripRequest request) {
        Trip trip = new Trip();
        trip.setFromLocationText(request.getFromLocation());
        trip.setDestinationText(request.getDestination());
        trip.setStartDate(request.getFromDate());
        trip.setEndDate(request.getToDate());
        trip.setBudgetAmount(null);
        trip.setBudgetPreference(request.getBudgetPreference() != null ? request.getBudgetPreference() : "MEDIUM");
        trip.setTravelerCount(request.getTravelerCount());
        trip.setTransportPreference(request.getTransportPreference());
        trip.setAccommodationPreference(request.getAccommodationPreference());
        if (request.getActivityPreferences() != null) {
            trip.setActivityPreference(String.join(",", request.getActivityPreferences()));
        }

        trip = tripRepository.save(trip);

        TripResponse response = new TripResponse();
        response.setTripId(trip.getTripId());
        response.setFromLocation(trip.getFromLocationText());
        response.setDestination(trip.getDestinationText());
        response.setFromDate(trip.getStartDate());
        response.setToDate(trip.getEndDate());
        response.setBudgetAmount(trip.getBudgetAmount());
        response.setBudgetCurrency(trip.getBudgetCurrency());
        response.setBudgetPreference(trip.getBudgetPreference());
        response.setTravelerCount(trip.getTravelerCount());
        response.setTransportPreference(trip.getTransportPreference());
        response.setAccommodationPreference(trip.getAccommodationPreference());
        response.setActivityPreference(trip.getActivityPreference());
        response.setStatus(trip.getStatus());
        return response;
    }

    @Transactional(readOnly = true)
    public Trip getTripEntity(UUID tripId) {
        return tripRepository.findById(tripId)
                .orElseThrow(() -> new IllegalArgumentException("Trip not found: " + tripId));
    }
}

