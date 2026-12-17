package com.liveplayerauction.auction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AuctionPlayerRepository extends JpaRepository<AuctionPlayer, Long> {

    List<AuctionPlayer> findByAuctionIdOrderByOrderNoAsc(Long auctionId);

    boolean existsByAuctionIdAndPlayerId(Long auctionId, Long playerId);

    boolean existsByAuctionIdAndStatus(Long auctionId, AuctionPlayerStatus status);

    int countByAuctionId(Long auctionId);
}