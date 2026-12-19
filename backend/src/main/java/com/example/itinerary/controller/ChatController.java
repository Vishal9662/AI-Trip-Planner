package com.example.itinerary.controller;

import com.example.itinerary.dto.ChatRequest;
import com.example.itinerary.dto.ChatResponse;
import com.example.itinerary.entity.Trip;
import com.example.itinerary.service.ChatService;
import com.example.itinerary.service.TripService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/trips/{tripId}/chat")
@CrossOrigin(origins = "*")
public class ChatController {

    private final TripService tripService;
    private final ChatService chatService;

    public ChatController(TripService tripService, ChatService chatService) {
        this.tripService = tripService;
        this.chatService = chatService;
    }

    @PostMapping
    public ResponseEntity<ChatResponse> chat(@PathVariable UUID tripId,
                                             @Valid @RequestBody ChatRequest request) {
        Trip trip = tripService.getTripEntity(tripId);
        ChatResponse res = chatService.handleChat(trip, request);
        return ResponseEntity.ok(res);
    }
}

