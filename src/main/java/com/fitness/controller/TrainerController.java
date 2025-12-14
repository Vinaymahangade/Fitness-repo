package com.fitness.controller;

import com.fitness.dto.ApiResponse;
import com.fitness.dto.TrainerResponse;
import com.fitness.service.TrainerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@Slf4j
@RestController
@RequestMapping("/api/trainers")
@CrossOrigin(origins = "*", maxAge = 3600)
public class TrainerController {

    private final TrainerService trainerService;

    public TrainerController(TrainerService trainerService) {
        this.trainerService = trainerService;
    }

    // ================= GET ALL TRAINERS =================
    @GetMapping
    public ResponseEntity<ApiResponse<List<TrainerResponse>>> getAllTrainers(
            @RequestHeader("X-User-Id") Long currentUserId) {

        log.info("Fetching all trainers");

        ResponseEntity<List<TrainerResponse>> serviceResponse =
                trainerService.getAllTrainers(currentUserId);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(serviceResponse.getBody()));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Failed to fetch trainers"));
    }

    // ================= GET TRAINER BY ID =================
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<TrainerResponse>> getTrainerById(
            @PathVariable Long id,
            @RequestHeader("X-User-Id") Long currentUserId) {

        log.info("Fetching trainer: {}", id);

        ResponseEntity<TrainerResponse> serviceResponse =
                trainerService.getTrainerById(id, currentUserId);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(serviceResponse.getBody()));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Trainer not found"));
    }

    // ================= GET FOLLOWED TRAINERS =================
    @GetMapping("/followed")
    public ResponseEntity<ApiResponse<List<TrainerResponse>>> getUserFollowedTrainers(
            @RequestHeader("X-User-Id") Long userId) {

        log.info("Fetching followed trainers for user: {}", userId);

        ResponseEntity<List<TrainerResponse>> serviceResponse =
                trainerService.getUserFollowedTrainers(userId);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(serviceResponse.getBody()));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Failed to fetch followed trainers"));
    }

    // ================= FOLLOW TRAINER =================
    @PostMapping("/{trainerId}/follow")
    public ResponseEntity<ApiResponse<Void>> followTrainer(
            @PathVariable Long trainerId,
            @RequestHeader("X-User-Id") Long userId) {

        log.info("User {} following trainer {}", userId, trainerId);

        ResponseEntity<Void> serviceResponse =
                trainerService.followTrainer(userId, trainerId);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(null, "Trainer followed successfully"));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Failed to follow trainer"));
    }

    // ================= UNFOLLOW TRAINER =================
    @DeleteMapping("/{trainerId}/follow")
    public ResponseEntity<ApiResponse<Void>> unfollowTrainer(
            @PathVariable Long trainerId,
            @RequestHeader("X-User-Id") Long userId) {

        log.info("User {} unfollowing trainer {}", userId, trainerId);

        ResponseEntity<Void> serviceResponse =
                trainerService.unfollowTrainer(userId, trainerId);

        if (serviceResponse.getStatusCode().is2xxSuccessful()) {
            return ResponseEntity
                    .status(serviceResponse.getStatusCode())
                    .body(ApiResponse.ok(null, "Trainer unfollowed successfully"));
        }

        return ResponseEntity
                .status(serviceResponse.getStatusCode())
                .body(ApiResponse.error("Failed to unfollow trainer"));
    }
}
