package com.liveplayerauction.team.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record TeamRequest(
        @NotBlank String name,
        @NotNull Long ownerId,
        @Min(value = 1, message = "Budget must be at least 1 lakh") long totalBudget,
        @Min(value = 1, message = "Max squad must be at least 1") int maxSquad,
        @Min(value = 0, message = "Max foreign cannot be negative") int maxForeign
) {
}