package com.example.itinerary.service;

import com.example.itinerary.dto.HotelOption;
import com.example.itinerary.dto.TravelSuggestionsResponse;
import com.example.itinerary.integration.BusProvider;
import com.example.itinerary.integration.FlightProvider;
import com.example.itinerary.integration.HotelProvider;
import com.example.itinerary.integration.TrainProvider;
import com.example.itinerary.transport.TransportOption;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CompletableFuture;

/**
 * Fetches and aggregates real-time travel options (flights, trains, buses, hotels)
 * from configured providers. Handles errors per provider and returns partial results.
 */
@Service
public class TravelDataService {

    private static final Logger log = LoggerFactory.getLogger(TravelDataService.class);

    private final FlightProvider flightProvider;
    private final TrainProvider trainProvider;
    private final BusProvider busProvider;
    private final HotelProvider hotelProvider;

    public TravelDataService(FlightProvider flightProvider,
                             TrainProvider trainProvider,
                             BusProvider busProvider,
                             HotelProvider hotelProvider) {
        this.flightProvider = flightProvider;
        this.trainProvider = trainProvider;
        this.busProvider = busProvider;
        this.hotelProvider = hotelProvider;
    }

    /**
     * Fetch all travel suggestions for the given trip parameters.
     * Each category is fetched independently; failures in one do not affect others.
     */
    public TravelSuggestionsResponse getSuggestions(String source, String destination,
                                                    LocalDate date, int travelers) {
        TravelSuggestionsResponse response = new TravelSuggestionsResponse();
        response.setSource(source);
        response.setDestination(destination);
        response.setDate(date);
        response.setTravelers(travelers);
        response.setMessage(String.format(
                "For your trip from %s to %s on %s, here are the available options:",
                source, destination, date));

        response.setFlights(fetchFlights(source, destination, date, travelers));
        response.setTrains(fetchTrains(source, destination, date, travelers));
        response.setBuses(fetchBuses(source, destination, date, travelers));
        response.setHotels(fetchHotels(destination, date, date.plusDays(1), travelers));

        return response;
    }

    /**
     * Fetch suggestions for a date range (e.g. trip start to end). Uses start date for outbound
     * transport and destination for hotels; end date for return can be added later if needed.
     */
    public TravelSuggestionsResponse getSuggestions(String source, String destination,
                                                    LocalDate startDate, LocalDate endDate,
                                                    int travelers) {
        TravelSuggestionsResponse response = getSuggestions(source, destination, startDate, travelers);
        response.setHotels(fetchHotels(destination, startDate, endDate, travelers));
        return response;
    }

    private List<TransportOption> fetchFlights(String from, String to, LocalDate date, int travelers) {
        try {
            return flightProvider.search(from, to, date, travelers);
        } catch (Exception e) {
            log.warn("Flight provider failed for {} -> {} on {}: {}", from, to, date, e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<TransportOption> fetchTrains(String from, String to, LocalDate date, int travelers) {
        try {
            return trainProvider.search(from, to, date, travelers);
        } catch (Exception e) {
            log.warn("Train provider failed for {} -> {} on {}: {}", from, to, date, e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<TransportOption> fetchBuses(String from, String to, LocalDate date, int travelers) {
        try {
            return busProvider.search(from, to, date, travelers);
        } catch (Exception e) {
            log.warn("Bus provider failed for {} -> {} on {}: {}", from, to, date, e.getMessage());
            return new ArrayList<>();
        }
    }

    private List<HotelOption> fetchHotels(String location, LocalDate checkIn, LocalDate checkOut, int guests) {
        try {
            return hotelProvider.search(location, checkIn, checkOut, guests);
        } catch (Exception e) {
            log.warn("Hotel provider failed for {}: {}", location, e.getMessage());
            return new ArrayList<>();
        }
    }
}
