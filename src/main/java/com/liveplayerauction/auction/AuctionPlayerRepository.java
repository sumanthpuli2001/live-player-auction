package com.liveplayerauction.auction;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.Instant;
import java.util.List;

public interface AuctionPlayerRepository extends JpaRepository<AuctionPlayer, Long> {

    List<AuctionPlayer> findByAuctionIdOrderByOrderNoAsc(Long auctionId);

    boolean existsByAuctionIdAndPlayerId(Long auctionId, Long playerId);

    boolean existsByAuctionIdAndStatus(Long auctionId, AuctionPlayerStatus status);

    int countByAuctionId(Long auctionId);

    long countByAuctionIdAndSoldToTeamIdAndStatus(Long auctionId, Long teamId,
                                                  AuctionPlayerStatus status);

    List<AuctionPlayer> findByStatus(AuctionPlayerStatus status);

    // used by the squad API
    List<AuctionPlayer> findBySoldToTeamIdAndStatus(Long teamId, AuctionPlayerStatus status);

    @Query("select count(ap) from AuctionPlayer ap "
            + "where ap.auction.id = :auctionId and ap.soldToTeam.id = :teamId "
            + "and ap.status = com.liveplayerauction.auction.AuctionPlayerStatus.SOLD "
            + "and ap.player.foreignPlayer = true")
    long countForeignBought(@Param("auctionId") Long auctionId,
                            @Param("teamId") Long teamId);
}