package com.carrentz.pricing.controller;

import com.carrentz.pricing.dto.PriceCalculationRequest;
import com.carrentz.pricing.dto.PriceCalculationResponse;
import com.carrentz.pricing.strategy.PriceCalculationStrategy;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.math.BigDecimal;
import java.util.Map;

/**
 * REST Controller for calculating estimated ride prices based on different strategies.
 * Accessible by both authenticated USERS and ADMINS.
 */
@RestController
@RequestMapping("/api/v1/pricing")
@RequiredArgsConstructor
public class PriceController {

    private static final Logger logger = LoggerFactory.getLogger(PriceController.class);

    // Inject all beans that implement the PriceCalculationStrategy interface
    // The key will be the bean name (e.g., "distanceBasedPricing", "durationBasedPricing")
    private final Map<String, PriceCalculationStrategy> priceStrategies;

    /**
     * Calculates the estimated price for a potential ride based on provided parameters
     * and a selected pricing strategy.
     *
     * @param request DTO containing source/destination coordinates, routing profile,
     * and the desired strategy selector (bean name). Optionally includes duration.
     * @return ResponseEntity containing the calculated price and the strategy used.
     */
    @PostMapping("/calculate")
    public ResponseEntity<PriceCalculationResponse> calculatePrice(@Valid @RequestBody PriceCalculationRequest request) {
        logger.info("Received price calculation request with strategy: {}", request.getStrategySelector());

        // Find the strategy bean based on the selector string
        PriceCalculationStrategy strategy = priceStrategies.get(request.getStrategySelector());

        if (strategy == null) {
            logger.warn("Invalid pricing strategy selected: {}", request.getStrategySelector());
            // Consider throwing a custom exception or returning a 400 Bad Request
            return ResponseEntity.badRequest().body(null); // Or provide an error DTO
        }

        BigDecimal calculatedPrice;

        // Decide which method to call based on strategy or presence of duration
        // For simplicity, if requestedDurationSeconds is provided, we assume duration strategy method.
        // Otherwise, we use the source/destination method.
        if ("durationBasedPricing".equals(request.getStrategySelector()) && request.getRequestedDurationSeconds() != null) {
            calculatedPrice = strategy.calculatePriceForTimeDuration(
                    request.getSourceLat(), request.getSourceLng(),
                    request.getDestLat(), request.getDestLng(),
                    request.getProfile(),
                    request.getRequestedDurationSeconds()
            );
        } else {
            // Use calculatePriceForSrcDest for distance strategy or as fallback/estimate for duration strategy
            calculatedPrice = strategy.calculatePriceForSrcDest(
                    request.getSourceLat(), request.getSourceLng(),
                    request.getDestLat(), request.getDestLng(),
                    request.getProfile()
            );
        }


        PriceCalculationResponse response = PriceCalculationResponse.builder()
                .estimatedPrice(calculatedPrice)
                .strategyUsed(request.getStrategySelector())
                .build();

        logger.info("Price calculation successful using strategy '{}': {}", request.getStrategySelector(), calculatedPrice);
        return ResponseEntity.ok(response);
    }
}
