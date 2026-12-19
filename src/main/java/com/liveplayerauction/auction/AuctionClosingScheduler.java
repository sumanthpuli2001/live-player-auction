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
    private final RedisBidRepository redisBidRepository;

    /** Runs every second and closes every LIVE player whose time is over. */
    @Scheduled(fixedRate = 1000)
    public void closeExpiredPlayers() {
        long now = System.currentTimeMillis();
        for (AuctionPlayer ap : auctionPlayerRepository.findByStatus(AuctionPlayerStatus.LIVE)) {
            long endsAtMillis = currentEndTime(ap);
            if (endsAtMillis > 0 && endsAtMillis <= now) {
                try {
                    auctionClosingService.closePlayer(ap.getId());
                } catch (Exception e) {
                    log.error("Could not close auction player {}", ap.getId(), e);
                }
            }
        }
    }

    /** Live end time from Redis (it can be extended), or the database time as a fallback. */
    private long currentEndTime(AuctionPlayer ap) {
        LiveBidState state = redisBidRepository.get(ap.getId());
        if (state != null) {
            return state.endsAtMillis();
        }
        Instant endsAt = ap.getEndsAt();
        return endsAt == null ? 0 : endsAt.toEpochMilli();
    }
}