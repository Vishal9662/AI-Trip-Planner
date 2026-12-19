package com.example.itinerary.dto;

import jakarta.validation.constraints.NotNull;

public class ModifyItineraryRequest {

    @NotNull
    private Integer baseVersion;

    @NotNull
    private String patchJson;

    private String reason;

    public Integer getBaseVersion() {
        return baseVersion;
    }

    public void setBaseVersion(Integer baseVersion) {
        this.baseVersion = baseVersion;
    }

    public String getPatchJson() {
        return patchJson;
    }

    public void setPatchJson(String patchJson) {
        this.patchJson = patchJson;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}

