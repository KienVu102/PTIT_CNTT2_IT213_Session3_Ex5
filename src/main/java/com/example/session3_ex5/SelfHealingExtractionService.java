package com.example.session3_ex5;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.ai.converter.BeanOutputConverter;
import org.springframework.beans.factory.ObjectProvider;
import org.springframework.stereotype.Service;

@Service
public class SelfHealingExtractionService {

    private final ChatClient chatClient;
    private final BeanOutputConverter<ExtractionResult> outputConverter;

    public SelfHealingExtractionService(ObjectProvider<ChatClient.Builder> chatClientBuilderProvider) {
        ChatClient.Builder chatClientBuilder = chatClientBuilderProvider.getIfAvailable();
        this.chatClient = chatClientBuilder != null ? chatClientBuilder.build() : null;
        this.outputConverter = new BeanOutputConverter<>(ExtractionResult.class);
    }

    public ExtractionResult extractWithRetry(String rawText, int maxRetries) {
        if (this.chatClient == null) {
            throw new IllegalStateException("ChatClient is not configured. Add a Spring AI model starter and API key.");
        }

        int attempts = Math.max(1, maxRetries + 1);
        StringBuilder errorFeedback = new StringBuilder();
        String prompt = buildInitialPrompt(rawText);

        for (int attempt = 1; attempt <= attempts; attempt++) {
            String aiResponse = callModel(prompt);

            try {
                return outputConverter.convert(aiResponse);
            }
            catch (RuntimeException ex) {
                if (attempt == attempts) {
                    return ExtractionResult.fallback();
                }

                errorFeedback.append("Attempt ")
                        .append(attempt)
                        .append(": ")
                        .append(ex.getMessage())
                        .append(System.lineSeparator());

                prompt = buildRepairPrompt(rawText, aiResponse, errorFeedback.toString());
            }
        }

        return ExtractionResult.fallback();
    }

    private String callModel(String prompt) {
        return this.chatClient.prompt()
                .user(prompt)
                .call()
                .content();
    }

    private String buildInitialPrompt(String rawText) {
        return """
                Extract a structured record from the raw text.
                Return only valid JSON. Do not include Markdown fences or explanation.

                Required output format:
                %s

                Raw text:
                %s
                """.formatted(outputConverter.getFormat(), rawText);
    }

    private String buildRepairPrompt(String rawText, String invalidResponse, String errorFeedback) {
        return """
                The previous response could not be parsed as the required JSON object.
                Fix the JSON and return only valid JSON.

                Jackson error feedback:
                %s

                Required output format:
                %s

                Original raw text:
                %s

                Invalid previous response:
                %s
                """.formatted(errorFeedback, outputConverter.getFormat(), rawText, invalidResponse);
    }
}
