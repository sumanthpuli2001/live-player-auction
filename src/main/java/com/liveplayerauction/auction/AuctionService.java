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

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class AuctionService {

    private final AuctionRepository auctionRepository;
    private final AuctionPlayerRepository auctionPlayerRepository;
    private final PlayerRepository playerRepository;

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
}