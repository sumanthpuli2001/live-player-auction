package com.liveplayerauction.auction.dto;

import com.liveplayerauction.auction.AuctionStatus;

public record AuctionResponse(
        Long id,
        String name,
        AuctionStatus status
) {
}