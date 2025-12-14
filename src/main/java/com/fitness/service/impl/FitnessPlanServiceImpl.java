package com.fitness.service.impl;

import com.fitness.dto.FitnessPlanRequest;
import com.fitness.dto.FitnessPlanResponse;
import com.fitness.entity.FitnessPlan;
import com.fitness.entity.Trainer;
import com.fitness.entity.User;
import com.fitness.repository.FitnessPlanRepository;
import com.fitness.repository.SubscriptionRepository;
import com.fitness.repository.TrainerRepository;
import com.fitness.repository.UserRepository;
import com.fitness.service.FitnessPlanService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class FitnessPlanServiceImpl implements FitnessPlanService {

    private final FitnessPlanRepository fitnessPlanRepository;
    private final TrainerRepository trainerRepository;
    private final UserRepository userRepository;
    private final SubscriptionRepository subscriptionRepository;

    public FitnessPlanServiceImpl(FitnessPlanRepository fitnessPlanRepository,
                                  TrainerRepository trainerRepository,
                                  UserRepository userRepository,
                                  SubscriptionRepository subscriptionRepository) {
        this.fitnessPlanRepository = fitnessPlanRepository;
        this.trainerRepository = trainerRepository;
        this.userRepository = userRepository;
        this.subscriptionRepository = subscriptionRepository;
    }

    // ================= CREATE PLAN =================
    @Override
    public ResponseEntity<FitnessPlanResponse> createPlan(Long trainerId, FitnessPlanRequest request) {

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found"));

        FitnessPlan plan = FitnessPlan.builder()
                .title(request.getTitle())
                .description(request.getDescription())
                .price(request.getPrice())
                .durationDays(request.getDurationDays())
                .trainer(trainer)
                .build();

        FitnessPlan savedPlan = fitnessPlanRepository.save(plan);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(convertToResponse(savedPlan, trainerId, false));
    }

    // ================= UPDATE PLAN =================
    @Override
    public ResponseEntity<FitnessPlanResponse> updatePlan(
            Long planId,
            Long trainerId,
            FitnessPlanRequest request) {

        FitnessPlan plan = fitnessPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        if (!plan.getTrainer().getId().equals(trainerId)) {
            throw new IllegalArgumentException("You can only update your own plans");
        }

        plan.setTitle(request.getTitle());
        plan.setDescription(request.getDescription());
        plan.setPrice(request.getPrice());
        plan.setDurationDays(request.getDurationDays());

        FitnessPlan updatedPlan = fitnessPlanRepository.save(plan);

        return ResponseEntity.ok(
                convertToResponse(updatedPlan, trainerId, false)
        );
    }

    // ================= DELETE PLAN =================
    @Override
    public ResponseEntity<Void> deletePlan(Long planId, Long trainerId) {

        FitnessPlan plan = fitnessPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        if (!plan.getTrainer().getId().equals(trainerId)) {
            throw new IllegalArgumentException("You can only delete your own plans");
        }

        fitnessPlanRepository.delete(plan);

        return ResponseEntity.noContent().build();
    }

    // ================= GET PLAN BY ID =================
    @Override
    public ResponseEntity<FitnessPlanResponse> getPlanById(
            Long planId,
            Long currentUserId) {

        FitnessPlan plan = fitnessPlanRepository.findById(planId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        boolean isSubscribed =
                subscriptionRepository.existsByUserIdAndFitnessPlanId(currentUserId, planId);

        return ResponseEntity.ok(
                convertToResponse(plan, plan.getTrainer().getId(), isSubscribed)
        );
    }

    // ================= GET ALL PLANS =================
    @Override
    public ResponseEntity<List<FitnessPlanResponse>> getAllPlans(Long currentUserId) {

        List<FitnessPlanResponse> plans = fitnessPlanRepository.findAll()
                .stream()
                .map(plan -> {
                    boolean isSubscribed =
                            subscriptionRepository.existsByUserIdAndFitnessPlanId(
                                    currentUserId, plan.getId());
                    return convertToResponse(
                            plan, plan.getTrainer().getId(), isSubscribed);
                })
                .collect(Collectors.toList());

        return ResponseEntity.ok(plans);
    }

    // ================= GET TRAINER PLANS =================
    @Override
    public ResponseEntity<List<FitnessPlanResponse>> getTrainerPlans(
            Long trainerId,
            Long currentUserId) {

        List<FitnessPlanResponse> plans =
                fitnessPlanRepository.findByTrainerId(trainerId)
                        .stream()
                        .map(plan -> {
                            boolean isSubscribed =
                                    subscriptionRepository.existsByUserIdAndFitnessPlanId(
                                            currentUserId, plan.getId());
                            return convertToResponse(plan, trainerId, isSubscribed);
                        })
                        .collect(Collectors.toList());

        return ResponseEntity.ok(plans);
    }

    // ================= USER FEED =================
    @Override
    public ResponseEntity<List<FitnessPlanResponse>> getUserFeedPlans(Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<FitnessPlanResponse> feedPlans =
                user.getFollowedTrainers()
                        .stream()
                        .flatMap(trainer -> trainer.getFitnessPlans().stream())
                        .map(plan -> {
                            boolean isSubscribed =
                                    subscriptionRepository.existsByUserIdAndFitnessPlanId(
                                            userId, plan.getId());
                            return convertToResponse(
                                    plan, plan.getTrainer().getId(), isSubscribed);
                        })
                        .collect(Collectors.toList());

        return ResponseEntity.ok(feedPlans);
    }

    // ================= HELPER =================
    private FitnessPlanResponse convertToResponse(
            FitnessPlan plan,
            Long trainerId,
            boolean isSubscribed) {

        return FitnessPlanResponse.builder()
                .id(plan.getId())
                .title(plan.getTitle())
                .description(plan.getDescription())
                .price(plan.getPrice())
                .durationDays(plan.getDurationDays())
                .createdAt(plan.getCreatedAt())
                .updatedAt(plan.getUpdatedAt())
                .trainerId(trainerId)
                .trainerName(plan.getTrainer().getFullName())
                .isSubscribed(isSubscribed)
                .build();
    }
}
