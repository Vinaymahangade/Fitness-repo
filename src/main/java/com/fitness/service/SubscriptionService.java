package com.fitness.service;

import com.fitness.dto.SubscriptionResponse;
import org.springframework.http.ResponseEntity;

import java.util.List;

public interface SubscriptionService {

	ResponseEntity<SubscriptionResponse> subscribePlan(Long userId, Long fitnessPlanId);

	ResponseEntity<List<SubscriptionResponse>> getUserSubscriptions(Long userId);

	ResponseEntity<Boolean> isUserSubscribed(Long userId, Long fitnessPlanId);
}
