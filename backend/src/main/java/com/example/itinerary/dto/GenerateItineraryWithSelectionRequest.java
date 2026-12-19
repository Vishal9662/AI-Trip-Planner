package com.example.itinerary.dto;

import com.example.itinerary.transport.TransportOption;

/**
 * Request payload for generating an itinerary based on a selected transport
 * option and an optional hotel.
 */
public class GenerateItineraryWithSelectionRequest {

    private TransportOption transport;
    private HotelOption hotel;

    public TransportOption getTransport() {
        return transport;
    }

    public void setTransport(TransportOption transport) {
        this.transport = transport;
    }

    public HotelOption getHotel() {
        return hotel;
    }

    public void setHotel(HotelOption hotel) {
        this.hotel = hotel;
    }
}

