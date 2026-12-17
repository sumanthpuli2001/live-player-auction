package com.liveplayerauction.auction.dto;

import jakarta.validation.constraints.NotBlank;

public record AuctionRequest(
        @NotBlank String name
) {
}