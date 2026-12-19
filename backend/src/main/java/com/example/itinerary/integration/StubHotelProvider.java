package com.example.itinerary.integration;

import com.example.itinerary.dto.HotelOption;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * Returns sample hotel options when no external hotel API is configured or as fallback.
 */
@Component
public class StubHotelProvider implements HotelProvider {

    @Override
    public List<HotelOption> search(String location, LocalDate checkIn, LocalDate checkOut, int guests) {
        List<HotelOption> options = new ArrayList<>();

        options.add(hotel("Grand Plaza Hotel", location, "MG Road, " + location,
                new BigDecimal("4500"), "INR", "4.2", "Available", "Booking.com", null));
        options.add(hotel("Ibis Budget", location, "Airport Road, " + location,
                new BigDecimal("2200"), "INR", "3.8", "5 rooms left", "Ibis", null));
        options.add(hotel("Taj Gateway", location, "City Centre, " + location,
                new BigDecimal("8500"), "INR", "4.7", "Available", "Taj", null));
        options.add(hotel("OYO Townhouse", location, "Near Railway Station, " + location,
                new BigDecimal("1800"), "INR", "3.5", "12 rooms left", "OYO", null));
        options.add(hotel("Radisson Blu", location, "Business District, " + location,
                new BigDecimal("6200"), "INR", "4.5", "3 rooms left", "Radisson", null));

        return options;
    }

    private static HotelOption hotel(String name, String location, String address,
                                     BigDecimal pricePerNight, String currency, String rating,
                                     String availability, String provider, String bookingUrl) {
        HotelOption h = new HotelOption();
        h.setHotelName(name);
        h.setLocation(location);
        h.setAddress(address);
        h.setPricePerNight(pricePerNight);
        h.setCurrency(currency);
        h.setRating(rating);
        h.setAvailability(availability);
        h.setProvider(provider);
        h.setBookingUrl(bookingUrl);
        return h;
    }
}
