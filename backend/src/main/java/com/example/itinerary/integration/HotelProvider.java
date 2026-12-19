package com.example.itinerary.integration;

import com.example.itinerary.dto.HotelOption;

import java.time.LocalDate;
import java.util.List;

public interface HotelProvider {

    List<HotelOption> search(String location, LocalDate checkIn, LocalDate checkOut, int guests);
}
