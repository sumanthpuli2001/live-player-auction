package com.liveplayerauction.auction;

import com.liveplayerauction.auction.dto.ResultEvent;
import com.liveplayerauction.team.Team;
import com.liveplayerauction.team.TeamRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;

@Slf4j
@Service
@RequiredArgsConstructor
public class AuctionClosingService {

    private final AuctionPlayerRepository auctionPlayerRepository;
    private final AuctionRepository auctionRepository;
    private final TeamRepository teamRepository;
    private final RedisBidRepository redisBidRepository;
    private final AuctionEventPublisher eventPublisher;

    @Transactional
    public void closePlayer(Long auctionPlayerId) {
        AuctionPlayer ap = auctionPlayerRepository.findById(auctionPlayerId).orElse(null);
        if (ap == null || ap.getStatus() != AuctionPlayerStatus.LIVE) {
            return;
        }

        // 1. Stop new bids first
        redisBidRepository.close(auctionPlayerId);

        // 2. Read the final state
        LiveBidState state = redisBidRepository.get(auctionPlayerId);
        if (state != null) {
            ap.setEndsAt(Instant.ofEpochMilli(state.endsAtMillis()));
        }

        // 3. Decide the result
        ResultEvent event;
        String playerName = ap.getPlayer().getName();
        if (state == null || state.highestTeamId() == 0) {
            ap.setStatus(AuctionPlayerStatus.UNSOLD);
            log.info("Player {} UNSOLD", playerName);
            event = new ResultEvent(ap.getId(), playerName, "UNSOLD", null, null);
        } else {
            Team team = teamRepository.findById(state.highestTeamId()).orElseThrow();
            team.setRemainingBudget(team.getRemainingBudget() - state.highestBid());
            teamRepository.save(team);

            ap.setStatus(AuctionPlayerStatus.SOLD);
            ap.setSoldPrice(state.highestBid());
            ap.setSoldToTeam(team);
            log.info("Player {} SOLD to {} for {} lakh",
                    playerName, team.getName(), state.highestBid());
            event = new ResultEvent(ap.getId(), playerName, "SOLD",
                    state.highestBid(), team.getName());
        }

        auctionPlayerRepository.save(ap);

        // 4. Remove the live state
        redisBidRepository.delete(auctionPlayerId);

        // 5. If no player is waiting any more, the auction is finished
        Auction auction = ap.getAuction();
        if (!auctionPlayerRepository.existsByAuctionIdAndStatus(
                auction.getId(), AuctionPlayerStatus.PENDING)) {
            auction.setStatus(AuctionStatus.COMPLETED);
            auctionRepository.save(auction);
            log.info("Auction {} COMPLETED", auction.getId());
        }

        // 6. Tell every connected screen
        eventPublisher.publishResult(auction.getId(), event);
    }
}