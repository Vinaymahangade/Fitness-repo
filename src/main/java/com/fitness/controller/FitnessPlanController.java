package com.fitness.controller;

import com.fitness.dto.ApiResponse;
import com.fitness.dto.FitnessPlanRequest;
import com.fitness.dto.FitnessPlanResponse;
import com.fitness.service.FitnessPlanService;
import jakarta.validation.Valid;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/fitness-plans")
@CrossOrigin(origins = "*", maxAge = 3600)
public class FitnessPlanController {

    private final FitnessPlanService fitnessPlanService;

    public FitnessPlanController(FitnessPlanService fitnessPlanService) {
        this.fitnessPlanService = fitnessPlanService;
    }

    // ================= CREATE PLAN =================
    @PostMapping
    public ResponseEntity<ApiResponse<FitnessPlanResponse>> createPlan(
            @RequestHeader("X-User-Id") Long trainerId,
            @Valid @RequestBody FitnessPlanRequest request) {

        log.info("Creating fitness plan for trainer: {}", trainerId);

        ResponseEntity<FitnessPlanResponse> serviceResponse =
                fitnessPlanService.createPlan(trainerId, request);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(
                            serviceResponse.getBody(),
                            "Plan created successfully"
                    ));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Failed to create plan"));
    }

    // ================= UPDATE PLAN =================
    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<FitnessPlanResponse>> updatePlan(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long trainerId,
            @Valid @RequestBody FitnessPlanRequest request) {

        log.info("Updating fitness plan: {}", id);

        ResponseEntity<FitnessPlanResponse> serviceResponse =
                fitnessPlanService.updatePlan(id, trainerId, request);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(
                            serviceResponse.getBody(),
                            "Plan updated successfully"
                    ));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Failed to update plan"));
    }

    // ================= DELETE PLAN =================
    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deletePlan(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long trainerId) {

        log.info("Deleting fitness plan: {}", id);

        ResponseEntity<Void> serviceResponse =
                fitnessPlanService.deletePlan(id, trainerId);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(null, "Plan deleted successfully"));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Failed to delete plan"));
    }

    // ================= GET PLAN BY ID =================
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<FitnessPlanResponse>> getPlanById(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long currentUserId) {

        log.info("Fetching plan: {}", id);

        ResponseEntity<FitnessPlanResponse> serviceResponse =
                fitnessPlanService.getPlanById(id, currentUserId);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(serviceResponse.getBody()));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Plan not found"));
    }

    // ================= GET ALL PLANS =================
    @GetMapping
    public ResponseEntity<ApiResponse<List<FitnessPlanResponse>>> getAllPlans(
            @RequestHeader("X-User-Id") Long currentUserId) {

        log.info("Fetching all fitness plans");

        ResponseEntity<List<FitnessPlanResponse>> serviceResponse =
                fitnessPlanService.getAllPlans(currentUserId);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(serviceResponse.getBody()));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Failed to fetch plans"));
    }

    // ================= GET TRAINER PLANS =================
    @GetMapping("/trainer/{trainerId}")
    public ResponseEntity<ApiResponse<List<FitnessPlanResponse>>> getTrainerPlans(
            @PathVariable Long trainerId,
            @RequestHeader("X-User-Id") Long currentUserId) {

        log.info("Fetching plans for trainer: {}", trainerId);

        ResponseEntity<List<FitnessPlanResponse>> serviceResponse =
                fitnessPlanService.getTrainerPlans(trainerId, currentUserId);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(serviceResponse.getBody()));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Failed to fetch trainer plans"));
    }

    // ================= USER FEED =================
    @GetMapping("/feed")
    public ResponseEntity<ApiResponse<List<FitnessPlanResponse>>> getUserFeedPlans(
            @RequestHeader("X-User-Id") Long userId) {

        log.info("Fetching personalized feed for user: {}", userId);

        ResponseEntity<List<FitnessPlanResponse>> serviceResponse =
                fitnessPlanService.getUserFeedPlans(userId);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(serviceResponse.getBody()));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Failed to fetch feed"));
    }
}
