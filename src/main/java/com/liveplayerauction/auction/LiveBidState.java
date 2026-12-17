package com.liveplayerauction.auction;

public record LiveBidState(
        Long auctionPlayerId,
        String status,
        long highestBid,
        Long highestTeamId,
        long nextMinBid,
        long endsAtMillis
) {
}