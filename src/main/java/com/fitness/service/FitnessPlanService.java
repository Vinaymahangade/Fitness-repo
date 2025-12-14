package com.fitness.service;

import com.fitness.dto.FitnessPlanRequest;
import com.fitness.dto.FitnessPlanResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface FitnessPlanService {

	ResponseEntity<FitnessPlanResponse> createPlan(Long trainerId, FitnessPlanRequest request);

	ResponseEntity<FitnessPlanResponse> updatePlan(Long planId, Long trainerId, FitnessPlanRequest request);

	ResponseEntity<Void> deletePlan(Long planId, Long trainerId);

	ResponseEntity<FitnessPlanResponse> getPlanById(Long planId, Long currentUserId);

	ResponseEntity<List<FitnessPlanResponse>> getAllPlans(Long currentUserId);

	ResponseEntity<List<FitnessPlanResponse>> getTrainerPlans(Long trainerId, Long currentUserId);

	ResponseEntity<List<FitnessPlanResponse>> getUserFeedPlans(Long userId);
}
