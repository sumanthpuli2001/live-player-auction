package com.liveplayerauction.auction.dto;

public record ResultEvent(
        Long auctionPlayerId,
        String playerName,
        String status,
        Long soldPrice,
        String soldToTeam
) {
}