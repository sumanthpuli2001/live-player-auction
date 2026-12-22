package com.liveplayerauction.auction;

import com.liveplayerauction.auction.dto.AuctionPlayerResponse;
import com.liveplayerauction.auction.dto.AuctionRequest;
import com.liveplayerauction.auction.dto.AuctionResponse;
import com.liveplayerauction.player.Player;
import com.liveplayerauction.player.PlayerRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class AuctionService {

    private static final long BIDDING_SECONDS = 60;

    private final AuctionRepository auctionRepository;
    private final AuctionPlayerRepository auctionPlayerRepository;
    private final PlayerRepository playerRepository;
    private final RedisBidRepository redisBidRepository;
    private final com.liveplayerauction.team.TeamRepository teamRepository;
    private final AuctionEventPublisher eventPublisher;

    public AuctionResponse create(AuctionRequest request) {
        Auction auction = Auction.builder()
                .name(request.name())
                .status(AuctionStatus.CREATED)
                .build();
        return toResponse(auctionRepository.save(auction));
    }

    public Page<AuctionResponse> getAll(Pageable pageable) {
        return auctionRepository.findAll(pageable).map(this::toResponse);
    }

    public AuctionResponse getById(Long id) {
        return toResponse(findAuction(id));
    }

    @Transactional
    public AuctionPlayerResponse addPlayer(Long auctionId, Long playerId) {
        Auction auction = findAuction(auctionId);
        if (auction.getStatus() == AuctionStatus.COMPLETED) {
            throw new IllegalArgumentException("Auction is already completed");
        }
        Player player = playerRepository.findById(playerId)
                .orElseThrow(() -> new NoSuchElementException("Player not found with id " + playerId));
        if (auctionPlayerRepository.existsByAuctionIdAndPlayerId(auctionId, playerId)) {
            throw new IllegalArgumentException("Player is already in this auction");
        }

        AuctionPlayer ap = AuctionPlayer.builder()
                .auction(auction)
                .player(player)
                .orderNo(auctionPlayerRepository.countByAuctionId(auctionId) + 1)
                .status(AuctionPlayerStatus.PENDING)
                .build();
        return toPlayerResponse(auctionPlayerRepository.save(ap));
    }

    @Transactional(readOnly = true)
    public List<AuctionPlayerResponse> getPlayers(Long auctionId) {
        findAuction(auctionId);
        return auctionPlayerRepository.findByAuctionIdOrderByOrderNoAsc(auctionId)
                .stream().map(this::toPlayerResponse).toList();
    }

    @Transactional
    public AuctionResponse start(Long auctionId) {
        Auction auction = findAuction(auctionId);
        if (auction.getStatus() != AuctionStatus.CREATED) {
            throw new IllegalArgumentException("Only a CREATED auction can be started");
        }
        if (auctionPlayerRepository.countByAuctionId(auctionId) == 0) {
            throw new IllegalArgumentException("Add players before starting the auction");
        }
        auction.setStatus(AuctionStatus.LIVE);
        return toResponse(auctionRepository.save(auction));
    }

    @Transactional
    public AuctionPlayerResponse openPlayer(Long auctionPlayerId) {
        AuctionPlayer ap = auctionPlayerRepository.findById(auctionPlayerId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Auction player not found with id " + auctionPlayerId));
        Long auctionId = ap.getAuction().getId();

        if (ap.getAuction().getStatus() != AuctionStatus.LIVE) {
            throw new IllegalArgumentException("Auction is not live");
        }
        if (ap.getStatus() != AuctionPlayerStatus.PENDING) {
            throw new IllegalArgumentException("Player is not PENDING");
        }
        if (auctionPlayerRepository.existsByAuctionIdAndStatus(auctionId, AuctionPlayerStatus.LIVE)) {
            throw new IllegalArgumentException("Another player is already live");
        }

        Instant endsAt = Instant.now().plusSeconds(BIDDING_SECONDS);
        ap.setStatus(AuctionPlayerStatus.LIVE);
        ap.setEndsAt(endsAt);
        auctionPlayerRepository.save(ap);

        redisBidRepository.open(ap.getId(), ap.getPlayer().getBasePrice(), endsAt.toEpochMilli());
        eventPublisher.publishOpen(auctionId, new com.liveplayerauction.auction.dto.OpenEvent(
                ap.getId(), ap.getPlayer().getName(),
                ap.getPlayer().getBasePrice(), endsAt.toEpochMilli()));
        return toPlayerResponse(ap);
    }

    private Auction findAuction(Long id) {
        return auctionRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Auction not found with id " + id));
    }

    private AuctionResponse toResponse(Auction a) {
        return new AuctionResponse(a.getId(), a.getName(), a.getStatus());
    }

    private AuctionPlayerResponse toPlayerResponse(AuctionPlayer ap) {
        return new AuctionPlayerResponse(
                ap.getId(),
                ap.getAuction().getId(),
                ap.getPlayer().getId(),
                ap.getPlayer().getName(),
                ap.getOrderNo(),
                ap.getStatus(),
                ap.getPlayer().getBasePrice(),
                ap.getSoldPrice(),
                ap.getSoldToTeam() == null ? null : ap.getSoldToTeam().getName(),
                ap.getEndsAt());
    }
    @Transactional(readOnly = true)
    public com.liveplayerauction.auction.dto.LiveStateResponse liveState(Long auctionPlayerId) {
        AuctionPlayer ap = auctionPlayerRepository.findById(auctionPlayerId)
                .orElseThrow(() -> new NoSuchElementException(
                        "Auction player not found with id " + auctionPlayerId));
        LiveBidState s = redisBidRepository.get(auctionPlayerId);
        if (s == null) {
            return new com.liveplayerauction.auction.dto.LiveStateResponse(
                    ap.getId(), ap.getPlayer().getName(), ap.getStatus().name(),
                    ap.getSoldPrice() == null ? 0 : ap.getSoldPrice(), null,
                    ap.getSoldToTeam() == null ? null : ap.getSoldToTeam().getName(),
                    ap.getPlayer().getBasePrice(), 0);
        }
        String teamName = s.highestTeamId() == 0 ? null
                : teamRepository.findById(s.highestTeamId()).map(t -> t.getName()).orElse(null);
        return new com.liveplayerauction.auction.dto.LiveStateResponse(
                ap.getId(), ap.getPlayer().getName(), ap.getStatus().name(),
                s.highestBid(), s.highestTeamId() == 0 ? null : s.highestTeamId(),
                teamName, s.nextMinBid(), s.endsAtMillis());
    }


}