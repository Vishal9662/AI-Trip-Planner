package com.example.itinerary.repository;

import com.example.itinerary.entity.ChatMessage;
import com.example.itinerary.entity.Trip;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface ChatMessageRepository extends JpaRepository<ChatMessage, UUID> {

    List<ChatMessage> findByTripOrderByCreatedAtAsc(Trip trip);
}

