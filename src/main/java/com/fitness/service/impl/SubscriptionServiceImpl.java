package com.fitness.service.impl;

import com.fitness.dto.SubscriptionResponse;
import com.fitness.entity.FitnessPlan;
import com.fitness.entity.Subscription;
import com.fitness.entity.User;
import com.fitness.repository.FitnessPlanRepository;
import com.fitness.repository.SubscriptionRepository;
import com.fitness.repository.UserRepository;
import com.fitness.service.SubscriptionService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

@Slf4j
@Service
public class SubscriptionServiceImpl implements SubscriptionService {

    private final SubscriptionRepository subscriptionRepository;
    private final UserRepository userRepository;
    private final FitnessPlanRepository fitnessPlanRepository;

    public SubscriptionServiceImpl(SubscriptionRepository subscriptionRepository,
                                   UserRepository userRepository,
                                   FitnessPlanRepository fitnessPlanRepository) {
        this.subscriptionRepository = subscriptionRepository;
        this.userRepository = userRepository;
        this.fitnessPlanRepository = fitnessPlanRepository;
    }

    // ================= SUBSCRIBE =================
    @Override
    public ResponseEntity<SubscriptionResponse> subscribePlan(
            Long userId,
            Long fitnessPlanId) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new IllegalArgumentException("User not found"));

        FitnessPlan plan = fitnessPlanRepository.findById(fitnessPlanId)
                .orElseThrow(() -> new IllegalArgumentException("Plan not found"));

        if (subscriptionRepository.existsByUserIdAndFitnessPlanId(userId, fitnessPlanId)) {
            return ResponseEntity
                    .status(HttpStatus.CONFLICT)
                    .build();
        }

        LocalDateTime expiresAt =
                LocalDateTime.now().plusDays(plan.getDurationDays());

        Subscription subscription = Subscription.builder()
                .user(user)
                .fitnessPlan(plan)
                .expiresAt(expiresAt)
                .build();

        Subscription savedSubscription =
                subscriptionRepository.save(subscription);

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(convertToResponse(savedSubscription));
    }

    // ================= GET USER SUBSCRIPTIONS =================
    @Override
    public ResponseEntity<List<SubscriptionResponse>> getUserSubscriptions(
            Long userId) {

        List<SubscriptionResponse> subscriptions =
                subscriptionRepository.findByUserId(userId)
                        .stream()
                        .map(this::convertToResponse)
                        .collect(Collectors.toList());

        return ResponseEntity.ok(subscriptions);
    }

    // ================= CHECK SUBSCRIPTION =================
    @Override
    public ResponseEntity<Boolean> isUserSubscribed(
            Long userId,
            Long fitnessPlanId) {

        boolean isSubscribed =
                subscriptionRepository.existsByUserIdAndFitnessPlanId(
                        userId, fitnessPlanId);

        return ResponseEntity.ok(isSubscribed);
    }

    // ================= HELPER =================
    private SubscriptionResponse convertToResponse(
            Subscription subscription) {

        return SubscriptionResponse.builder()
                .id(subscription.getId())
                .userId(subscription.getUser().getId())
                .fitnessPlanId(subscription.getFitnessPlan().getId())
                .planTitle(subscription.getFitnessPlan().getTitle())
                .subscribedAt(subscription.getSubscribedAt())
                .expiresAt(subscription.getExpiresAt())
                .build();
    }
}
