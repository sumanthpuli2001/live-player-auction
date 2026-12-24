package com.liveplayerauction.auction;

import com.liveplayerauction.auction.dto.PlayerResultResponse;
import com.liveplayerauction.auction.dto.SquadResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequiredArgsConstructor
public class ResultController {

    private final ResultService resultService;

    @GetMapping("/teams/{teamId}/squad")
    public SquadResponse squad(@PathVariable Long teamId) {
        return resultService.getSquad(teamId);
    }

    @GetMapping("/auctions/{auctionId}/results")
    public List<PlayerResultResponse> results(@PathVariable Long auctionId) {
        return resultService.getResults(auctionId);
    }
}