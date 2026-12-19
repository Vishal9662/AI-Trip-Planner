package com.example.itinerary.transport;

import com.example.itinerary.integration.BusProvider;
import com.example.itinerary.integration.FlightProvider;
import com.example.itinerary.integration.TrainProvider;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.Collections;
import java.util.List;

/**
 * Aggregates transport options from flight/train/bus providers.
 * Used by itinerary generation to inject real-time options into the AI prompt.
 */
@Service
public class TransportAggregator {

    private final FlightProvider flightProvider;
    private final TrainProvider trainProvider;
    private final BusProvider busProvider;

    public TransportAggregator(FlightProvider flightProvider,
                               TrainProvider trainProvider,
                               BusProvider busProvider) {
        this.flightProvider = flightProvider;
        this.trainProvider = trainProvider;
        this.busProvider = busProvider;
    }

    /**
     * Search for transport options by mode (FLIGHT, TRAIN, BUS).
     * Returns empty list if mode is unsupported or provider fails.
     */
    public List<TransportOption> search(String mode,
                                        String from,
                                        String to,
                                        LocalDate date,
                                        int travelerCount) {
        if (mode == null) {
            return Collections.emptyList();
        }
        switch (mode.toUpperCase()) {
            case "FLIGHT":
                return flightProvider.search(from, to, date, travelerCount);
            case "TRAIN":
                return trainProvider.search(from, to, date, travelerCount);
            case "BUS":
                return busProvider.search(from, to, date, travelerCount);
            default:
                return Collections.emptyList();
        }
    }
}
