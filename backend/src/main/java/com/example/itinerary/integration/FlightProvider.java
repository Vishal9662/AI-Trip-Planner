package com.example.itinerary.integration;

import com.example.itinerary.transport.TransportOption;

import java.time.LocalDate;
import java.util.List;

public interface FlightProvider {

    List<TransportOption> search(String from, String to, LocalDate date, int travelers);
}
