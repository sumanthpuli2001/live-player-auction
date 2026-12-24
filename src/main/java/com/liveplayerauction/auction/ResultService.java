package com.liveplayerauction.auction;

import com.liveplayerauction.auction.dto.PlayerResultResponse;
import com.liveplayerauction.auction.dto.SquadResponse;
import com.liveplayerauction.team.Team;
import com.liveplayerauction.team.TeamRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class ResultService {

    private final AuctionRepository auctionRepository;
    private final AuctionPlayerRepository auctionPlayerRepository;
    private final TeamRepository teamRepository;

    // all players bought by one team
    public SquadResponse getSquad(Long teamId) {
        Team team = teamRepository.findById(teamId)
                .orElseThrow(() -> new NoSuchElementException("Team not found with id " + teamId));

        List<PlayerResultResponse> players = auctionPlayerRepository
                .findBySoldToTeamIdAndStatus(teamId, AuctionPlayerStatus.SOLD)
                .stream().map(this::toResult).toList();

        return new SquadResponse(team.getId(), team.getName(),
                team.getRemainingBudget(), players);
    }

    // finished players (SOLD or UNSOLD) of one auction
    public List<PlayerResultResponse> getResults(Long auctionId) {
        if (!auctionRepository.existsById(auctionId)) {
            throw new NoSuchElementException("Auction not found with id " + auctionId);
        }
        return auctionPlayerRepository.findByAuctionIdOrderByOrderNoAsc(auctionId)
                .stream()
                .filter(ap -> ap.getStatus() == AuctionPlayerStatus.SOLD
                        || ap.getStatus() == AuctionPlayerStatus.UNSOLD)
                .map(this::toResult)
                .toList();
    }

    private PlayerResultResponse toResult(AuctionPlayer ap) {
        return new PlayerResultResponse(
                ap.getId(),
                ap.getPlayer().getName(),
                ap.getStatus(),
                ap.getSoldPrice(),
                ap.getSoldToTeam() == null ? null : ap.getSoldToTeam().getName());
    }
}