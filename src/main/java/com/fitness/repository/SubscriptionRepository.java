package com.fitness.repository;

import com.fitness.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {

    List<Subscription> findByUserId(Long userId);

    List<Subscription> findByFitnessPlanTrainerId(Long trainerId);

    Optional<Subscription> findByUserIdAndFitnessPlanId(Long userId, Long fitnessPlanId);

    boolean existsByUserIdAndFitnessPlanId(Long userId, Long fitnessPlanId);
}
