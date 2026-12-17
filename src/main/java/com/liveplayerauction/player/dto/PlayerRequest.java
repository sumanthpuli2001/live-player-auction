package com.liveplayerauction.player.dto;

import com.liveplayerauction.player.Skill;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record PlayerRequest(
        @NotBlank String name,
        @NotBlank String country,
        @NotNull Skill skill,
        boolean foreignPlayer,
        @Min(value = 1, message = "Base price must be at least 1 lakh") long basePrice
) {
}