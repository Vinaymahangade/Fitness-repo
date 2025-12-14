package com.fitness.service.impl;

import com.fitness.dto.TrainerResponse;
import com.fitness.entity.Trainer;
import com.fitness.entity.User;
import com.fitness.repository.TrainerRepository;
import com.fitness.repository.UserRepository;
import com.fitness.service.TrainerService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class TrainerServiceImpl implements TrainerService {

    private final TrainerRepository trainerRepository;
    private final UserRepository userRepository;

    public TrainerServiceImpl(TrainerRepository trainerRepository,
                              UserRepository userRepository) {
        this.trainerRepository = trainerRepository;
        this.userRepository = userRepository;
    }

    // ================= GET TRAINER BY ID =================
    @Override
    public ResponseEntity<TrainerResponse> getTrainerById(
            Long trainerId,
            Long currentUserId) {

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found"));

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        boolean isFollowed =
                user.getFollowedTrainers().contains(trainer);

        return ResponseEntity.ok(
                convertToResponse(trainer, isFollowed)
        );
    }

    // ================= GET ALL TRAINERS =================
    @Override
    public ResponseEntity<List<TrainerResponse>> getAllTrainers(
            Long currentUserId) {

        User user = userRepository.findById(currentUserId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<TrainerResponse> trainers =
                trainerRepository.findAll()
                        .stream()
                        .map(trainer -> {
                            boolean isFollowed =
                                    user.getFollowedTrainers().contains(trainer);
                            return convertToResponse(trainer, isFollowed);
                        })
                        .collect(Collectors.toList());

        return ResponseEntity.ok(trainers);
    }

    // ================= GET FOLLOWED TRAINERS =================
    @Override
    public ResponseEntity<List<TrainerResponse>> getUserFollowedTrainers(
            Long userId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        List<TrainerResponse> trainers =
                user.getFollowedTrainers()
                        .stream()
                        .map(trainer -> convertToResponse(trainer, true))
                        .collect(Collectors.toList());

        return ResponseEntity.ok(trainers);
    }

    // ================= FOLLOW TRAINER =================
    @Override
    public ResponseEntity<Void> followTrainer(
            Long userId,
            Long trainerId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found"));

        if (!user.getFollowedTrainers().contains(trainer)) {
            user.getFollowedTrainers().add(trainer);
            userRepository.save(user);
            log.info("User {} followed trainer {}", userId, trainerId);
        }

        return ResponseEntity.ok().build();
    }

    // ================= UNFOLLOW TRAINER =================
    @Override
    public ResponseEntity<Void> unfollowTrainer(
            Long userId,
            Long trainerId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found"));

        if (user.getFollowedTrainers().contains(trainer)) {
            user.getFollowedTrainers().remove(trainer);
            userRepository.save(user);
            log.info("User {} unfollowed trainer {}", userId, trainerId);
        }

        return ResponseEntity.ok().build();
    }

    // ================= CHECK FOLLOW =================
    @Override
    public ResponseEntity<Boolean> isUserFollowingTrainer(
            Long userId,
            Long trainerId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        Trainer trainer = trainerRepository.findById(trainerId)
                .orElseThrow(() -> new IllegalArgumentException("Trainer not found"));

        boolean isFollowing =
                user.getFollowedTrainers().contains(trainer);

        return ResponseEntity.ok(isFollowing);
    }

    // ================= HELPER =================
    private TrainerResponse convertToResponse(
            Trainer trainer,
            boolean isFollowed) {

        return TrainerResponse.builder()
                .id(trainer.getId())
                .fullName(trainer.getFullName())
                .email(trainer.getEmail())
                .bio(trainer.getBio())
                .createdAt(trainer.getCreatedAt())
                .isFollowed(isFollowed)
                .build();
    }
}
