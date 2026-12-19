package com.liveplayerauction.auction.dto;

public record BidEvent(
        Long auctionPlayerId,
        String playerName,
        Long teamId,
        String teamName,
        long amount,
        long nextMinBid,
        long endsAtMillis
) {
}