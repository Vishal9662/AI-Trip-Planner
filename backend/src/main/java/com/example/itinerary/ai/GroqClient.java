package com.example.itinerary.ai;

import org.springframework.ai.chat.prompt.ChatOptions;
import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.ai.openai.OpenAiChatOptions;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.stereotype.Component;
import org.springframework.web.reactive.function.client.WebClient;
import reactor.core.publisher.Mono;

/**
 * Groq client using the OpenAI-compatible endpoint:
 * base URL: https://api.groq.com/openai/v1
 * path    : /chat/completions
 * <p>
 * This matches the working client you used earlier.
 */
@Component
public class GroqClient {

    private final WebClient webClient;
    private final String apiKey;
    private final OpenAiChatModel openAiChatModel;

    public GroqClient(
            @Value("${groq.api-key}") String apiKey,
            @Value("${groq.base-url:https://api.groq.com/openai}") String baseUrl,
            OpenAiChatModel openAiChatModel
    ) {
        this.apiKey = apiKey;
        this.openAiChatModel = openAiChatModel;
        this.webClient = WebClient.builder()
                .baseUrl(baseUrl)
                .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
                .defaultHeader(HttpHeaders.AUTHORIZATION, "Bearer " + apiKey)
                .build();
    }

    public Mono<String> chatCompletion(String model, String prompt) {
        ChatOptions chatOptions = OpenAiChatOptions.builder()
                .model(model)
                .temperature(0.7)
                .build();

        // Synchronous call using Spring AI, like your previous project
        String text = openAiChatModel.call(new Prompt(prompt, chatOptions))
                .getResult()
                .getOutput()
                .getText();
        return Mono.just(text);
    }
}

