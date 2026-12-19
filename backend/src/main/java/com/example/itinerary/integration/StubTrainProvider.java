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
 * Returns sample train options when no external train API is configured or as fallback.
 */
@Component
public class StubTrainProvider implements TrainProvider {

    @Override
    public List<TransportOption> search(String from, String to, LocalDate date, int travelers) {
        List<TransportOption> options = new ArrayList<>();
        ZoneOffset utc = ZoneOffset.UTC;

        options.add(transportOption("TRAIN", "Rajdhani Express (12301)", from, to,
                date.atTime(5, 30).atOffset(utc), date.atTime(14, 45).atOffset(utc),
                555, new BigDecimal("1850"), "INR", "Available", null));
        options.add(transportOption("TRAIN", "Shatabdi Express (12001)", from, to,
                date.atTime(6, 15).atOffset(utc), date.atTime(12, 30).atOffset(utc),
                375, new BigDecimal("1420"), "INR", "Available", null));
        options.add(transportOption("TRAIN", "Duronto Express (12213)", from, to,
                date.atTime(11, 0).atOffset(utc), date.atTime(19, 20).atOffset(utc),
                500, new BigDecimal("2100"), "INR", "2 seats left", null));
        options.add(transportOption("TRAIN", "Garib Rath (12213)", from, to,
                date.atTime(23, 10).atOffset(utc), date.plusDays(1).atTime(7, 30).atOffset(utc),
                500, new BigDecimal("950"), "INR", "Available", null));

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
