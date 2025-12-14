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
public class TrainerResponse {

    private Long id;
    private String fullName;
    private String email;
    private String bio;
    private LocalDateTime createdAt;
    private Boolean isFollowed;
}
