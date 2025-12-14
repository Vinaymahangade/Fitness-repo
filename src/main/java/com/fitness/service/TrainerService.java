package com.fitness.service;

import com.fitness.dto.TrainerResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface TrainerService {

	ResponseEntity<TrainerResponse> getTrainerById(Long trainerId, Long currentUserId);

	ResponseEntity<List<TrainerResponse>> getAllTrainers(Long currentUserId);

	ResponseEntity<List<TrainerResponse>> getUserFollowedTrainers(Long userId);

	ResponseEntity<Void> followTrainer(Long userId, Long trainerId);

	ResponseEntity<Void> unfollowTrainer(Long userId, Long trainerId);

	ResponseEntity<Boolean> isUserFollowingTrainer(Long userId, Long trainerId);
}
