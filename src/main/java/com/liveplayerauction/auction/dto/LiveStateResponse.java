package com.liveplayerauction.auction.dto;

public record LiveStateResponse(
        Long auctionPlayerId,
        String playerName,
        String status,
        long highestBid,
        Long highestTeamId,
        String highestTeamName,
        long nextMinBid,
        long endsAtMillis
) {
}