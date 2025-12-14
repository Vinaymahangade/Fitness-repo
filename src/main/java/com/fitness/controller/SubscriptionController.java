package com.fitness.controller;

import com.fitness.dto.ApiResponse;
import com.fitness.dto.SubscriptionRequest;
import com.fitness.dto.SubscriptionResponse;
import com.fitness.service.SubscriptionService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/subscriptions")
@CrossOrigin(origins = "*", maxAge = 3600)
public class SubscriptionController {

    private final SubscriptionService subscriptionService;

    public SubscriptionController(SubscriptionService subscriptionService) {
        this.subscriptionService = subscriptionService;
    }

    // ================= SUBSCRIBE =================
    @PostMapping
    public ResponseEntity<ApiResponse<SubscriptionResponse>> subscribe(
            @RequestHeader("X-User-Id") Long userId,
            @Valid @RequestBody SubscriptionRequest request) {

        log.info("User {} subscribing to plan {}", userId, request.getFitnessPlanId());

        ResponseEntity<SubscriptionResponse> serviceResponse =
                subscriptionService.subscribePlan(userId, request.getFitnessPlanId());

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(
                            serviceResponse.getBody(),
                            "Subscription created successfully"
                    ));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Subscription failed"));
    }

    // ================= GET USER SUBSCRIPTIONS =================
    @GetMapping
    public ResponseEntity<ApiResponse<List<SubscriptionResponse>>> getUserSubscriptions(
            @RequestHeader("X-User-Id") Long userId) {

        log.info("Fetching subscriptions for user: {}", userId);

        ResponseEntity<List<SubscriptionResponse>> serviceResponse =
                subscriptionService.getUserSubscriptions(userId);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(serviceResponse.getBody()));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Failed to fetch subscriptions"));
    }
}
