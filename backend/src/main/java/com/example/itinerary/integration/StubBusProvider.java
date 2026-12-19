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
 * Returns sample bus options when no external bus API is configured or as fallback.
 */
@Component
public class StubBusProvider implements BusProvider {

    @Override
    public List<TransportOption> search(String from, String to, LocalDate date, int travelers) {
        List<TransportOption> options = new ArrayList<>();
        ZoneOffset utc = ZoneOffset.UTC;

        options.add(transportOption("BUS", "RedBus (Volvo AC)", from, to,
                date.atTime(7, 0).atOffset(utc), date.atTime(14, 30).atOffset(utc),
                450, new BigDecimal("850"), "INR", "Available", null));
        options.add(transportOption("BUS", "AbhiBus (Sleeper)", from, to,
                date.atTime(22, 0).atOffset(utc), date.plusDays(1).atTime(6, 0).atOffset(utc),
                480, new BigDecimal("650"), "INR", "12 seats left", null));
        options.add(transportOption("BUS", "Goibibo (AC Seater)", from, to,
                date.atTime(10, 30).atOffset(utc), date.atTime(18, 0).atOffset(utc),
                450, new BigDecimal("720"), "INR", "Available", null));
        options.add(transportOption("BUS", "FlixBus (Premium)", from, to,
                date.atTime(15, 0).atOffset(utc), date.atTime(22, 45).atOffset(utc),
                465, new BigDecimal("990"), "INR", "5 seats left", null));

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
