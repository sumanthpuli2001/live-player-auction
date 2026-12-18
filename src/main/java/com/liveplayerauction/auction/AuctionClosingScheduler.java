package com.liveplayerauction.auction;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.Instant;

@Slf4j
@Component
@RequiredArgsConstructor
public class AuctionClosingScheduler {

    private final AuctionPlayerRepository auctionPlayerRepository;
    private final AuctionClosingService auctionClosingService;

    /** Runs every second and closes every LIVE player whose time is over. */
    @Scheduled(fixedRate = 1000)
    public void closeExpiredPlayers() {
        long now = System.currentTimeMillis();
        for (AuctionPlayer ap : auctionPlayerRepository.findByStatus(AuctionPlayerStatus.LIVE)) {
            Instant endsAt = ap.getEndsAt();
            if (endsAt != null && endsAt.toEpochMilli() <= now) {
                try {
                    auctionClosingService.closePlayer(ap.getId());
                } catch (Exception e) {
                    log.error("Could not close auction player {}", ap.getId(), e);
                }
            }
        }
    }
}