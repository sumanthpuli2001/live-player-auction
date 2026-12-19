package com.liveplayerauction.auction;

import com.liveplayerauction.auction.dto.BidEvent;
import com.liveplayerauction.auction.dto.BidRequest;
import com.liveplayerauction.auction.dto.BidResponse;
import com.liveplayerauction.team.Team;
import com.liveplayerauction.team.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class BidService {

    private final AuctionPlayerRepository auctionPlayerRepository;
    private final BidRepository bidRepository;
    private final TeamRepository teamRepository;
    private final RedisBidRepository redisBidRepository;
    private final BidIncrementService bidIncrementService;
    private final AuctionEventPublisher eventPublisher;

    @Transactional
    public BidResponse placeBid(String ownerEmail, BidRequest request) {
        Team team = teamRepository.findByOwnerEmail(ownerEmail)
                .orElseThrow(() -> new NoSuchElementException("You do not own a team"));

        if (bidRepository.existsByIdempotencyKey(request.idempotencyKey())) {
            throw new IllegalArgumentException("Duplicate bid request");
        }

        AuctionPlayer ap = auctionPlayerRepository.findById(request.auctionPlayerId())
                .orElseThrow(() -> new NoSuchElementException(
                        "Auction player not found with id " + request.auctionPlayerId()));
        if (ap.getStatus() != AuctionPlayerStatus.LIVE) {
            throw new IllegalArgumentException("Bidding is not open for this player");
        }

        Long auctionId = ap.getAuction().getId();

        if (request.amount() > team.getRemainingBudget()) {
            throw new IllegalArgumentException("Not enough budget. Remaining: "
                    + team.getRemainingBudget() + " lakh");
        }

        long bought = auctionPlayerRepository.countByAuctionIdAndSoldToTeamIdAndStatus(
                auctionId, team.getId(), AuctionPlayerStatus.SOLD);
        if (bought >= team.getMaxSquad()) {
            throw new IllegalArgumentException("Your squad is full");
        }

        if (ap.getPlayer().isForeignPlayer()) {
            long foreign = auctionPlayerRepository.countForeignBought(auctionId, team.getId());
            if (foreign >= team.getMaxForeign()) {
                throw new IllegalArgumentException("Foreign player limit reached");
            }
        }

        long increment = bidIncrementService.incrementFor(request.amount());
        long result = redisBidRepository.placeBid(ap.getId(), team.getId(),
                request.amount(), increment);

        if (result != 1) {
            throw new IllegalArgumentException(messageFor(result));
        }

        bidRepository.save(Bid.builder()
                .auctionPlayer(ap)
                .team(team)
                .amount(request.amount())
                .idempotencyKey(request.idempotencyKey())
                .createdAt(Instant.now())
                .build());

        // Push the new highest bid to every connected screen
        LiveBidState state = redisBidRepository.get(ap.getId());
        long endsAt = state == null ? 0 : state.endsAtMillis();
        eventPublisher.publishBid(auctionId, new BidEvent(ap.getId(), ap.getPlayer().getName(),
                team.getId(), team.getName(), request.amount(),
                request.amount() + increment, endsAt));

        return new BidResponse(ap.getId(), team.getId(), team.getName(),
                request.amount(), request.amount() + increment);
    }

    private String messageFor(long code) {
        return switch ((int) code) {
            case -1 -> "Bidding is not open for this player";
            case -2 -> "Bid is below the minimum bid";
            case -3 -> "Your team already has the highest bid";
            case -4 -> "Bidding time is over";
            default -> "Bid rejected";
        };
    }
}