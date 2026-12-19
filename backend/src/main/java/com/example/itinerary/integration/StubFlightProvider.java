package com.example.itinerary.integration;

import com.example.itinerary.transport.TransportOption;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.OffsetDateTime;
import java.time.ZoneOffset;
import java.util.ArrayList;
import java.util.List;

/**
 * Returns sample flight options when no external flight API is configured or as fallback.
 */
@Component
public class StubFlightProvider implements FlightProvider {

    @Override
    public List<TransportOption> search(String from, String to, LocalDate date, int travelers) {
        List<TransportOption> options = new ArrayList<>();
        ZoneOffset utc = ZoneOffset.UTC;

        options.add(transportOption("FLIGHT", "IndiGo", from, to,
                date.atTime(6, 30).atOffset(utc), date.atTime(8, 45).atOffset(utc),
                135, new BigDecimal("4200"), "INR", "Available", null));
        options.add(transportOption("FLIGHT", "Air India", from, to,
                date.atTime(9, 15).atOffset(utc), date.atTime(11, 30).atOffset(utc),
                135, new BigDecimal("5800"), "INR", "Available", null));
        options.add(transportOption("FLIGHT", "SpiceJet", from, to,
                date.atTime(14, 0).atOffset(utc), date.atTime(16, 20).atOffset(utc),
                140, new BigDecimal("3900"), "INR", "3 seats left", null));
        options.add(transportOption("FLIGHT", "Vistara", from, to,
                date.atTime(18, 45).atOffset(utc), date.atTime(21, 0).atOffset(utc),
                135, new BigDecimal("6200"), "INR", "Available", null));

        return options;
    }

    private static TransportOption transportOption(String mode, String provider, String from, String to,
                                                   OffsetDateTime depart, OffsetDateTime arrive,
                                                   int durationMin, BigDecimal price, String currency,
                                                   String availability, String bookingUrl) {
        TransportOption o = new TransportOption();
        o.setMode(mode);
        o.setProvider(provider);
        o.setFrom(from);
        o.setTo(to);
        o.setDepartAt(depart);
        o.setArriveAt(arrive);
        o.setDurationMinutes(durationMin);
        o.setPriceAmount(price);
        o.setPriceCurrency(currency);
        o.setAvailability(availability);
        o.setBookingUrl(bookingUrl);
        return o;
    }
}
