package com.liveplayerauction.auction.dto;

import jakarta.validation.constraints.NotNull;

public record AddPlayerToAuctionRequest(
        @NotNull Long playerId
) {
}