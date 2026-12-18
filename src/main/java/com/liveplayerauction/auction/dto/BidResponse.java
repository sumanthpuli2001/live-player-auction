package com.liveplayerauction.auction.dto;

public record BidResponse(
        Long auctionPlayerId,
        Long teamId,
        String teamName,
        long amount,
        long nextMinBid
) {
}