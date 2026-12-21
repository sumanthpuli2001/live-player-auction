package com.liveplayerauction.auction;

import com.liveplayerauction.auction.dto.AddPlayerToAuctionRequest;
import com.liveplayerauction.auction.dto.AuctionPlayerResponse;
import com.liveplayerauction.auction.dto.AuctionRequest;
import com.liveplayerauction.auction.dto.AuctionResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;
import com.liveplayerauction.auction.dto.LiveStateResponse;


import java.util.List;

@RestController
@RequestMapping("/auctions")
@RequiredArgsConstructor
public class AuctionController {

    private final AuctionService auctionService;

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuctionResponse> create(@Valid @RequestBody AuctionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(auctionService.create(request));
    }

    @GetMapping
    public Page<AuctionResponse> getAll(
            @ParameterObject @PageableDefault(size = 10, sort = "id") Pageable pageable) {
        return auctionService.getAll(pageable);
    }

    @GetMapping("/{id}")
    public AuctionResponse getById(@PathVariable Long id) {
        return auctionService.getById(id);
    }

    @PostMapping("/{id}/players")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<AuctionPlayerResponse> addPlayer(
            @PathVariable Long id, @Valid @RequestBody AddPlayerToAuctionRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(auctionService.addPlayer(id, request.playerId()));
    }

    @GetMapping("/{id}/players")
    public List<AuctionPlayerResponse> getPlayers(@PathVariable Long id) {
        return auctionService.getPlayers(id);
    }


    @PostMapping("/{id}/start")
    @PreAuthorize("hasAnyRole('ADMIN','AUCTIONEER')")
    public AuctionResponse start(@PathVariable Long id) {
        return auctionService.start(id);
    }

    @PostMapping("/players/{auctionPlayerId}/open")
    @PreAuthorize("hasAnyRole('ADMIN','AUCTIONEER')")
    public AuctionPlayerResponse openPlayer(@PathVariable Long auctionPlayerId) {
        return auctionService.openPlayer(auctionPlayerId);
    }
    @GetMapping("/players/{auctionPlayerId}/live")
    public LiveStateResponse liveState(@PathVariable Long auctionPlayerId) {
        return auctionService.liveState(auctionPlayerId);
    }
}