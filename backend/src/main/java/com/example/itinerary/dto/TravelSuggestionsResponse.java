package com.example.itinerary.dto;

import com.example.itinerary.transport.TransportOption;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Structured response for real-time travel options (flights, trains, buses, hotels).
 */
public class TravelSuggestionsResponse {

    private String source;
    private String destination;
    private LocalDate date;
    private int travelers;
    private String message;

    private List<TransportOption> flights = new ArrayList<>();
    private List<TransportOption> trains = new ArrayList<>();
    private List<TransportOption> buses = new ArrayList<>();
    private List<HotelOption> hotels = new ArrayList<>();

    public String getSource() {
        return source;
    }

    public void setSource(String source) {
        this.source = source;
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = destination;
    }

    public LocalDate getDate() {
        return date;
    }

    public void setDate(LocalDate date) {
        this.date = date;
    }

    public int getTravelers() {
        return travelers;
    }

    public void setTravelers(int travelers) {
        this.travelers = travelers;
    }

    public String getMessage() {
        return message;
    }

    public void setMessage(String message) {
        this.message = message;
    }

    public List<TransportOption> getFlights() {
        return flights;
    }

    public void setFlights(List<TransportOption> flights) {
        this.flights = flights != null ? flights : new ArrayList<>();
    }

    public List<TransportOption> getTrains() {
        return trains;
    }

    public void setTrains(List<TransportOption> trains) {
        this.trains = trains != null ? trains : new ArrayList<>();
    }

    public List<TransportOption> getBuses() {
        return buses;
    }

    public void setBuses(List<TransportOption> buses) {
        this.buses = buses != null ? buses : new ArrayList<>();
    }

    public List<HotelOption> getHotels() {
        return hotels;
    }

    public void setHotels(List<HotelOption> hotels) {
        this.hotels = hotels != null ? hotels : new ArrayList<>();
    }
}
