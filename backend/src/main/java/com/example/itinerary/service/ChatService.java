package com.example.itinerary.service;

import com.example.itinerary.dto.ChatRequest;
import com.example.itinerary.dto.ChatResponse;
import com.example.itinerary.entity.ChatMessage;
import com.example.itinerary.entity.ItineraryVersion;
import com.example.itinerary.entity.Trip;
import com.example.itinerary.repository.ChatMessageRepository;
import com.example.itinerary.repository.ItineraryVersionRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ChatService {

    private final ChatMessageRepository chatMessageRepository;
    private final ItineraryVersionRepository itineraryVersionRepository;
    private final AiModificationAgent aiModificationAgent;

    public ChatService(ChatMessageRepository chatMessageRepository,
                       ItineraryVersionRepository itineraryVersionRepository,
                       AiModificationAgent aiModificationAgent) {
        this.chatMessageRepository = chatMessageRepository;
        this.itineraryVersionRepository = itineraryVersionRepository;
        this.aiModificationAgent = aiModificationAgent;
    }

    @Transactional
    public ChatResponse handleChat(Trip trip, ChatRequest request) {
        ChatMessage userMsg = new ChatMessage();
        userMsg.setTrip(trip);
        userMsg.setRole("USER");
        userMsg.setContent(request.getMessage());
        chatMessageRepository.save(userMsg);

        ItineraryVersion current = itineraryVersionRepository
                .findFirstByTripOrderByVersionNumberDesc(trip)
                .orElse(null);

        AiModificationResult result = aiModificationAgent.modifyItinerary(trip, current, request.getMessage());

        ItineraryVersion updated = result.getUpdatedItineraryVersion();
        itineraryVersionRepository.save(updated);

        ChatMessage assistantMsg = new ChatMessage();
        assistantMsg.setTrip(trip);
        assistantMsg.setRole("ASSISTANT");
        assistantMsg.setContent(result.getReplyText());
        assistantMsg.setItineraryVersion(updated);
        chatMessageRepository.save(assistantMsg);

        ChatResponse response = new ChatResponse();
        response.setReply(result.getReplyText());
        response.setItineraryVersion(updated.getVersionNumber());
        response.setItineraryJson(updated.getItineraryJson());
        return response;
    }
}

