package com.liveplayerauction.auction.dto;

import java.util.List;

public record SquadResponse(
        Long teamId,
        String teamName,
        long remainingBudget,
        List<PlayerResultResponse> players
) {
}