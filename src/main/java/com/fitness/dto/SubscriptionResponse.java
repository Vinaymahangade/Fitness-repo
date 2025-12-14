package com.fitness.dto;

import com.fasterxml.jackson.annotation.JsonInclude;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@JsonInclude(JsonInclude.Include.NON_NULL)
public class SubscriptionResponse {

    private Long id;
    private Long userId;
    private Long fitnessPlanId;
    private String planTitle;
    private LocalDateTime subscribedAt;
    private LocalDateTime expiresAt;
}
