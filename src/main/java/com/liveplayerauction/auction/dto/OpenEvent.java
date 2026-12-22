package com.liveplayerauction.auction.dto;

public record OpenEvent(
        Long auctionPlayerId,
        String playerName,
        long basePrice,
        long endsAtMillis
) {
}