package com.liveplayerauction.team.dto;

public record TeamResponse(
        Long id,
        String name,
        Long ownerId,
        String ownerName,
        long totalBudget,
        long remainingBudget,
        int maxSquad,
        int maxForeign
) {
}