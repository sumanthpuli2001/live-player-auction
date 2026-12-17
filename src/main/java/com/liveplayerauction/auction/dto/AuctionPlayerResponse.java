package com.liveplayerauction.auction.dto;

import com.liveplayerauction.auction.AuctionPlayerStatus;

import java.time.Instant;

public record AuctionPlayerResponse(
        Long id,
        Long auctionId,
        Long playerId,
        String playerName,
        int orderNo,
        AuctionPlayerStatus status,
        long basePrice,
        Long soldPrice,
        String soldToTeam,
        Instant endsAt
) {
}