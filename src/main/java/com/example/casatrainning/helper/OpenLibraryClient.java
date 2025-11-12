package com.example.casatrainning.helper;

import io.github.resilience4j.circuitbreaker.CallNotPermittedException;
import io.github.resilience4j.circuitbreaker.CircuitBreaker;
import io.github.resilience4j.circuitbreaker.CircuitBreakerRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Supplier;

@Component
public class OpenLibraryClient {

    private final RestTemplate restTemplate;
    private final CircuitBreaker circuitBreaker;

    public OpenLibraryClient(CircuitBreakerRegistry registry) {
        this.restTemplate = new RestTemplate();
        this.circuitBreaker = registry.circuitBreaker("openLibrary");
    }

    public String searchBooks(String term) {
        Supplier<String> supplier = CircuitBreaker.decorateSupplier(circuitBreaker, () -> {
            String url = "https://openlibrary.org/search.json?q=" + term;
            ResponseEntity<String> response = restTemplate.getForEntity(url, String.class);
            if (!response.getStatusCode().is2xxSuccessful()) {
                throw new RuntimeException("External API error");
            }
            return response.getBody();
        });

        try {
            return supplier.get();
        } catch (CallNotPermittedException e) {
            // Circuit breaker OPEN → fail fast
            throw new ResponseStatusException(HttpStatus.SERVICE_UNAVAILABLE, "External service unavailable (circuit open)");
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.BAD_GATEWAY, "Error calling external API");
        }
    }
}
