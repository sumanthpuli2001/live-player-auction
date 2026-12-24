package com.liveplayerauction.auction.dto;

import com.liveplayerauction.auction.AuctionPlayerStatus;

public record PlayerResultResponse(
        Long auctionPlayerId,
        String playerName,
        AuctionPlayerStatus status,
        Long soldPrice,
        String teamName
) {
}