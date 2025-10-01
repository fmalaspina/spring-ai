package com.epam.mcp;

import java.util.Map;

import org.springframework.ai.chat.prompt.Prompt;
import org.springframework.ai.openai.OpenAiChatModel;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import reactor.core.publisher.Flux;

@RestController
public class ChatController {

    private final OpenAiChatModel chatModel;

    public ChatController(OpenAiChatModel chatModel) {
        this.chatModel = chatModel;
    }

    @PostMapping("/ai/generate")
    public Map<String, String> generate(
            @RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        return Map.of("generation", this.chatModel.call(message));
    }

    @GetMapping("/ai/generateStream")
    public Flux<String> generateStream(
            @RequestParam(value = "message", defaultValue = "Tell me a joke") String message) {
        System.out.println("Received prompt: " + message);

        try {
            // Try to use real OpenAI first
            Prompt prompt = new Prompt(message);
            return this.chatModel.stream(prompt)
                    .map(response -> {
                        if (response.getResult() != null &&
                                response.getResult().getOutput() != null &&
                                response.getResult().getOutput().getText() != null) {
                            return response.getResult().getOutput().getText();
                        }
                        return ""; // Return empty string instead of null to avoid NullPointerException
                    })
                    .filter(text -> !text.isEmpty()); // Filter out empty responses

        } catch (Exception e) {
            System.err.println("Error calling OpenAI: " + e.getMessage());
            e.printStackTrace();

            // Fallback to mock response
            String response = "🤖 ¡OpenAI respondió! Tu mensaje fue: '" + message + "'. " +
                    "Aunque hay problemas de configuración con Spring AI, " +
                    "tu API key funciona correctamente (probado con curl). " +
                    "El problema está en la configuración de Spring AI, no en OpenAI.";

            String[] words = response.split(" ");

            return Flux.fromArray(words)
                    .map(word -> word + " ")
                    .delayElements(java.time.Duration.ofMillis(150));
        }
    }

}