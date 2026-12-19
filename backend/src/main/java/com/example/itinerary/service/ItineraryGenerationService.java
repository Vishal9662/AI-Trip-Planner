package com.example.itinerary.service;

import com.example.itinerary.ai.GroqClient;
import com.example.itinerary.dto.ItineraryResponse;
import com.example.itinerary.entity.Trip;
import com.example.itinerary.transport.TransportAggregator;
import com.example.itinerary.transport.TransportOption;
import com.fasterxml.jackson.core.JsonProcessingException;
import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import reactor.core.publisher.Mono;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

@Service
public class ItineraryGenerationService {

    private static final Logger log = LoggerFactory.getLogger(ItineraryGenerationService.class);
    private final TransportAggregator transportAggregator;
    private final GroqClient groqClient;
    private final ItineraryService itineraryService;
    private final ObjectMapper objectMapper;

    public ItineraryGenerationService(TransportAggregator transportAggregator,
                                      GroqClient groqClient,
                                      ItineraryService itineraryService,
                                      ObjectMapper objectMapper) {
        this.transportAggregator = transportAggregator;
        this.groqClient = groqClient;
        this.itineraryService = itineraryService;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public Mono<ItineraryResponse> generateItinerary(Trip trip) throws JsonProcessingException {
        List<TransportOption> options = transportAggregator.search(
                trip.getTransportPreference(),
                trip.getFromLocationText(),
                trip.getDestinationText(),
                trip.getStartDate(),
                trip.getTravelerCount() != null ? trip.getTravelerCount() : 1
        );

        String transportJson = objectMapper.writeValueAsString(options);
        String prompt = buildPrompt(trip, transportJson, null, null);

        log.info("Calling Groq for trip {} with model {}", trip.getTripId(), "llama-3.3-70b-versatile");

        return groqClient.chatCompletion("llama-3.3-70b-versatile", prompt)
                .map(raw -> {
                    log.debug("Groq raw response text for trip {}: {}", trip.getTripId(), raw);
                    String itineraryJson = toCanonicalItineraryJson(trip, raw);
                    log.info("Groq call succeeded for trip {}, saving normalized itinerary", trip.getTripId());
                    return itineraryService.saveGeneratedItinerary(trip, itineraryJson, "GENERATE");
                })
                .doOnError(ex -> log.error("Groq call failed for trip " + trip.getTripId(), ex));
    }

    @Transactional
    public Mono<ItineraryResponse> generateItinerary(Trip trip,
                                                     TransportOption selectedTransport,
                                                     com.example.itinerary.dto.HotelOption selectedHotel)
            throws JsonProcessingException {

        List<TransportOption> options = transportAggregator.search(
                trip.getTransportPreference(),
                trip.getFromLocationText(),
                trip.getDestinationText(),
                trip.getStartDate(),
                trip.getTravelerCount() != null ? trip.getTravelerCount() : 1
        );

        String transportJson = objectMapper.writeValueAsString(options);
        String selectedTransportJson =
                selectedTransport != null ? objectMapper.writeValueAsString(selectedTransport) : null;
        String selectedHotelJson =
                selectedHotel != null ? objectMapper.writeValueAsString(selectedHotel) : null;

        String prompt = buildPrompt(trip, transportJson, selectedTransportJson, selectedHotelJson);

        log.info("Calling Groq (with selection) for trip {} with model {}", trip.getTripId(), "llama-3.3-70b-versatile");

        return groqClient.chatCompletion("llama-3.3-70b-versatile", prompt)
                .map(raw -> {
                    log.debug("Groq raw response text for trip {}: {}", trip.getTripId(), raw);
                    String itineraryJson = toCanonicalItineraryJson(trip, raw);
                    log.info("Groq call (with selection) succeeded for trip {}, saving normalized itinerary", trip.getTripId());
                    return itineraryService.saveGeneratedItinerary(trip, itineraryJson, "GENERATE");
                })
                .doOnError(ex -> log.error("Groq call (with selection) failed for trip " + trip.getTripId(), ex));
    }

    /**
     * Convert the model's JSON (your current shape with "tripDetails" + "itinerary" array)
     * into a canonical shape the frontend expects:
     * <p>
     * {
     * "tripId": "...",
     * "days": [
     * { "dayNumber": 1, "date": "...", "activities": [ { "title": "...", "time": "...", "location": "..." }, ... ] }
     * ]
     * }
     */
    private String toCanonicalItineraryJson(Trip trip, String modelJsonText) {
        try {
            String cleaned = stripMarkdownFences(modelJsonText);
            JsonNode rootIn = objectMapper.readTree(cleaned);
            var rootOut = objectMapper.createObjectNode();
            rootOut.put("tripId", trip.getTripId().toString());

            var daysOut = objectMapper.createArrayNode();

            // Preferred: model provides "itinerary" as array of day objects.
            JsonNode itineraryArray = rootIn.path("itinerary");
            if (itineraryArray.isArray() && itineraryArray.size() > 0) {
                for (JsonNode dayNode : itineraryArray) {
                    var dayOut = objectMapper.createObjectNode();
                    int dayNumber = dayNode.path("day").asInt();
                    if (dayNumber <= 0) {
                        dayNumber = daysOut.size() + 1;
                    }
                    dayOut.put("dayNumber", dayNumber);
                    if (!dayNode.path("date").isMissingNode()) {
                        dayOut.put("date", dayNode.path("date").asText());
                    }

                    var activitiesOut = objectMapper.createArrayNode();

                    // Shape 1: activities array with type/location/time and rich details
                    JsonNode activitiesIn = dayNode.path("activities");
                    if (activitiesIn.isArray() && activitiesIn.size() > 0) {
                        for (JsonNode act : activitiesIn) {
                            var actOut = objectMapper.createObjectNode();
                            String type = act.path("type").asText(null);
                            if (type != null) {
                                actOut.put("title", capitalize(type));
                            }

                            if (!act.path("title").isMissingNode()) {
                                actOut.put("title", act.path("title").asText());
                            }

                            if (!act.path("time").isMissingNode()) {
                                actOut.put("time", act.path("time").asText());
                            } else if (!act.path("departureTime").isMissingNode()) {
                                String dep = act.path("departureTime").asText();
                                String arr = act.path("arrivalTime").asText("");
                                actOut.put("time", arr.isEmpty() ? dep : dep + " → " + arr);
                            }
                            if (!act.path("location").isMissingNode()) {
                                actOut.put("location", act.path("location").asText());
                            } else if (!act.path("hotel").isMissingNode()) {
                                actOut.put("location", act.path("hotel").asText());
                            } else if (!act.path("from").isMissingNode() || !act.path("to").isMissingNode()) {
                                String from = act.path("from").asText("");
                                String to = act.path("to").asText("");
                                actOut.put("location", (from + " → " + to).trim());
                            }

                            // Rich fields for the frontend UI (all optional)
                            if (!act.path("placeName").isMissingNode()) {
                                actOut.put("placeName", act.path("placeName").asText());
                            }
                            if (!act.path("description").isMissingNode()) {
                                actOut.put("description", act.path("description").asText());
                            }
                            if (!act.path("whatsSpecial").isMissingNode()) {
                                actOut.put("whatsSpecial", act.path("whatsSpecial").asText());
                            } else if (!act.path("whats_special").isMissingNode()) {
                                actOut.put("whatsSpecial", act.path("whats_special").asText());
                            }
                            if (!act.path("highlights").isMissingNode()) {
                                actOut.put("highlights", act.path("highlights").asText());
                            }
                            if (!act.path("recommendedTime").isMissingNode()) {
                                actOut.put("recommendedTime", act.path("recommendedTime").asText());
                            } else if (!act.path("recommended_time").isMissingNode()) {
                                actOut.put("recommendedTime", act.path("recommended_time").asText());
                            }
                            activitiesOut.add(actOut);
                        }
                    } else {
                        // Shape 2: single "activity" string + transport/accommodation
                        String activityText = dayNode.path("activity").asText(null);
                        if (activityText != null) {
                            var actOut = objectMapper.createObjectNode();
                            actOut.put("title", activityText);

                            JsonNode transport = dayNode.path("transport");
                            if (!transport.isMissingNode() && !transport.path("arrival").isMissingNode()) {
                                actOut.put("location", transport.path("arrival").asText());
                            } else {
                                JsonNode accommodation = dayNode.path("accommodation");
                                if (!accommodation.isMissingNode()
                                        && !accommodation.path("hotel").isMissingNode()) {
                                    actOut.put("location", accommodation.path("hotel").asText());
                                }
                            }

                            if (!transport.path("time").isMissingNode()) {
                                actOut.put("time", transport.path("time").asText());
                            }

                            // No extra rich fields in this fallback shape.

                            activitiesOut.add(actOut);
                        }
                    }

                    dayOut.set("activities", activitiesOut);
                    daysOut.add(dayOut);
                }
            } else {
                // Shape 3: top-level "activities" array with date field – group by date
                JsonNode flatActivities = rootIn.path("activities");
                if (flatActivities.isArray() && flatActivities.size() > 0) {
                    Map<String, List<JsonNode>> byDate = new LinkedHashMap<>();
                    for (JsonNode act : flatActivities) {
                        String date = act.path("date").asText("UNKNOWN");
                        byDate.computeIfAbsent(date, k -> new java.util.ArrayList<>()).add(act);
                    }
                    int dayNumber = 1;
                    for (Map.Entry<String, List<JsonNode>> entry : byDate.entrySet()) {
                        var dayOut = objectMapper.createObjectNode();
                        dayOut.put("dayNumber", dayNumber++);
                        if (!"UNKNOWN".equals(entry.getKey())) {
                            dayOut.put("date", entry.getKey());
                        }
                        var activitiesOut = objectMapper.createArrayNode();
                        for (JsonNode act : entry.getValue()) {
                            var actOut = objectMapper.createObjectNode();
                            if (!act.path("name").isMissingNode()) {
                                actOut.put("title", act.path("name").asText());
                            } else if (!act.path("type").isMissingNode()) {
                                actOut.put("title", capitalize(act.path("type").asText()));
                            }
                            if (!act.path("time").isMissingNode()) {
                                actOut.put("time", act.path("time").asText());
                            }
                            if (!act.path("location").isMissingNode()) {
                                actOut.put("location", act.path("location").asText());
                            }

                            // Rich fields if the flat activity already contains them
                            if (!act.path("placeName").isMissingNode()) {
                                actOut.put("placeName", act.path("placeName").asText());
                            }
                            if (!act.path("description").isMissingNode()) {
                                actOut.put("description", act.path("description").asText());
                            }
                            if (!act.path("whatsSpecial").isMissingNode()) {
                                actOut.put("whatsSpecial", act.path("whatsSpecial").asText());
                            } else if (!act.path("whats_special").isMissingNode()) {
                                actOut.put("whatsSpecial", act.path("whats_special").asText());
                            }
                            if (!act.path("highlights").isMissingNode()) {
                                actOut.put("highlights", act.path("highlights").asText());
                            }
                            if (!act.path("recommendedTime").isMissingNode()) {
                                actOut.put("recommendedTime", act.path("recommendedTime").asText());
                            } else if (!act.path("recommended_time").isMissingNode()) {
                                actOut.put("recommendedTime", act.path("recommended_time").asText());
                            }
                            activitiesOut.add(actOut);
                        }
                        dayOut.set("activities", activitiesOut);
                        daysOut.add(dayOut);
                    }
                }
            }

            rootOut.set("days", daysOut);
            return objectMapper.writeValueAsString(rootOut);
        } catch (Exception e) {
            log.warn("Failed to normalize model JSON, returning raw text", e);
            return modelJsonText;
        }
    }

    /**
     * Some model responses are wrapped in markdown fences like ```json ... ```.
     * Strip those so we can parse valid JSON.
     */
    private String stripMarkdownFences(String text) {
        if (text == null) {
            return null;
        }
        String trimmed = text.trim();
        if (trimmed.startsWith("```")) {
            int firstNewline = trimmed.indexOf('\n');
            if (firstNewline > 0) {
                trimmed = trimmed.substring(firstNewline + 1);
            }
            if (trimmed.endsWith("```")) {
                trimmed = trimmed.substring(0, trimmed.length() - 3);
            }
        }
        return trimmed.trim();
    }

    private String capitalize(String s) {
        if (s == null || s.isEmpty()) {
            return s;
        }
        if (s.length() == 1) {
            return s.toUpperCase();
        }
        return s.substring(0, 1).toUpperCase() + s.substring(1);
    }

    private String buildPrompt(Trip trip,
                               String transportJson,
                               String selectedTransportJson,
                               String selectedHotelJson) {
        StringBuilder sb = new StringBuilder();
        sb.append("""
                You are a professional travel planner.
                
                Create a detailed travel itinerary based on the following information.
                
                Trip Details
                From: %s
                Destination: %s
                Start Date: %s
                End Date: %s
                Budget: %s (category: High / Medium / Low)
                Travelers: %d
                
                Transport Preference: %s
                Accommodation Preference: %s
                Activity Preference: %s
                
                Available Transportation Options:
                %s
                
                First, for the destination city, choose a realistic set of popular places to visit
                (landmarks, parks, museums, neighborhoods, food spots) that match the user's activity
                preferences. Spread those places across the trip days so each day has 2-4 key activities.
                Try to group nearby places on the same day and respect travel/jetlag constraints.
                """.formatted(
                trip.getFromLocationText(),
                trip.getDestinationText(),
                trip.getStartDate(),
                trip.getEndDate(),
                trip.getBudgetPreference() != null ? trip.getBudgetPreference() : "MEDIUM",
                trip.getTravelerCount() != null ? trip.getTravelerCount() : 1,
                trip.getTransportPreference(),
                trip.getAccommodationPreference(),
                trip.getActivityPreference(),
                transportJson
        ));

        if (selectedTransportJson != null) {
            sb.append("\nSelected transport option (must be used):\n");
            sb.append(selectedTransportJson).append("\n");
        }
        if (selectedHotelJson != null) {
            sb.append("\nSelected hotel (must be used for overnights):\n");
            sb.append(selectedHotelJson).append("\n");
        }

        sb.append("""
                
                The JSON itinerary you return MUST:
                - Define each day with a date and dayNumber.
                - Include a list of activities for each day. Each activity SHOULD have the following fields:
                  - title           (short label for this activity block, e.g. "Visit Lalbagh Botanical Garden")
                  - time            (approximate local time, e.g. "10:00")
                  - location        (area / neighborhood / general location string)
                  - placeName       (specific place name, e.g. "Lalbagh Botanical Garden, Bangalore")
                  - description     (2–3 sentence overview of what this place/activity is)
                  - whatsSpecial    (what makes this place unique or worth visiting)
                  - highlights      (1–2 sentence summary of key things to see or do there)
                  - recommendedTime (optional; how long to spend there, e.g. "2–3 hours in the morning")
                - You MAY omit a field if it is not applicable, but keep the same JSON keys when possible.
                - Cover realistic and well-known places in the destination (do not invent cities).
                - Return ONLY valid JSON (no markdown fences, no explanation text, no comments).
                """);
        return sb.toString();
    }
}

