package com.logistics.app.trip.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.Getter;
import lombok.Setter;

import java.time.LocalDateTime;

@Getter
@Setter
public class CheckpointForm {

    @NotBlank(message = "Location is required")
    private String location;

    @NotNull(message = "Reached-at time is required")
    private LocalDateTime reachedAt;

    private String notes;
}
