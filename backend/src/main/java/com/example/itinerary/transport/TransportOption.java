package com.example.itinerary.transport;

import java.math.BigDecimal;
import java.time.OffsetDateTime;

public class TransportOption {

    private String mode;
    private String provider;
    private String from;
    private String to;
    private OffsetDateTime departAt;
    private OffsetDateTime arriveAt;
    private Integer durationMinutes;
    private BigDecimal priceAmount;
    private String priceCurrency;
    private String bookingUrl;
    private String availability; // e.g. "Available", "2 seats left"

    public String getAvailability() {
        return availability;
    }

    public void setAvailability(String availability) {
        this.availability = availability;
    }

    public String getMode() {
        return mode;
    }

    public void setMode(String mode) {
        this.mode = mode;
    }

    public String getProvider() {
        return provider;
    }

    public void setProvider(String provider) {
        this.provider = provider;
    }

    public String getFrom() {
        return from;
    }

    public void setFrom(String from) {
        this.from = from;
    }

    public String getTo() {
        return to;
    }

    public void setTo(String to) {
        this.to = to;
    }

    public OffsetDateTime getDepartAt() {
        return departAt;
    }

    public void setDepartAt(OffsetDateTime departAt) {
        this.departAt = departAt;
    }

    public OffsetDateTime getArriveAt() {
        return arriveAt;
    }

    public void setArriveAt(OffsetDateTime arriveAt) {
        this.arriveAt = arriveAt;
    }

    public Integer getDurationMinutes() {
        return durationMinutes;
    }

    public void setDurationMinutes(Integer durationMinutes) {
        this.durationMinutes = durationMinutes;
    }

    public BigDecimal getPriceAmount() {
        return priceAmount;
    }

    public void setPriceAmount(BigDecimal priceAmount) {
        this.priceAmount = priceAmount;
    }

    public String getPriceCurrency() {
        return priceCurrency;
    }

    public void setPriceCurrency(String priceCurrency) {
        this.priceCurrency = priceCurrency;
    }

    public String getBookingUrl() {
        return bookingUrl;
    }

    public void setBookingUrl(String bookingUrl) {
        this.bookingUrl = bookingUrl;
    }
}

