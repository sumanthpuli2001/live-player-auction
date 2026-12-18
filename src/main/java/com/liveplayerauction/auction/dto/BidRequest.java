package com.liveplayerauction.auction.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record BidRequest(
        @NotNull Long auctionPlayerId,
        @Min(value = 1, message = "Amount must be at least 1 lakh") long amount,
        @NotBlank String idempotencyKey
) {
}