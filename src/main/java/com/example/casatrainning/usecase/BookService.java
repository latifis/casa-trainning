package com.example.casatrainning.usecase;

import com.example.casatrainning.helper.OpenLibraryClient;
import io.github.resilience4j.ratelimiter.RateLimiter;
import io.github.resilience4j.ratelimiter.RateLimiterRegistry;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.function.Supplier;

@Service
public class BookService {

    private final OpenLibraryClient openLibraryClient;
    private final RateLimiter rateLimiter;

    public BookService(OpenLibraryClient openLibraryClient, RateLimiterRegistry rateLimiterRegistry) {
        this.openLibraryClient = openLibraryClient;
        this.rateLimiter = rateLimiterRegistry.rateLimiter("bookSearch");
    }

    public String searchBooks(String query) {
        // Wrap with RateLimiter
        Supplier<String> limitedCall = RateLimiter.decorateSupplier(rateLimiter,
                () -> openLibraryClient.searchBooks(query)
        );

        try {
            return limitedCall.get();
        } catch (Exception e) {
            throw new ResponseStatusException(
                    HttpStatus.TOO_MANY_REQUESTS,
                    "Rate limit exceeded. Try again later."
            );
        }
    }
}
