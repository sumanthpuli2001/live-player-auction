package com.liveplayerauction.auction;

import com.liveplayerauction.auction.dto.BidRequest;
import com.liveplayerauction.auction.dto.BidResponse;
import com.liveplayerauction.player.Player;
import com.liveplayerauction.team.Team;
import com.liveplayerauction.team.TeamRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BidServiceTest {

    @Mock
    private AuctionPlayerRepository auctionPlayerRepository;

    @Mock
    private BidRepository bidRepository;

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private RedisBidRepository redisBidRepository;

    @Mock
    private BidIncrementService bidIncrementService;

    @Mock
    private AuctionEventPublisher eventPublisher;

    @InjectMocks
    private BidService bidService;

    private Team team;
    private AuctionPlayer livePlayer;

    @BeforeEach
    void setUp() {
        team = Team.builder().id(1L).name("Mumbai Kings")
                .totalBudget(10000).remainingBudget(10000)
                .maxSquad(25).maxForeign(8).build();

        Auction auction = Auction.builder().id(1L).name("Mega")
                .status(AuctionStatus.LIVE).build();
        Player player = Player.builder().id(2L).name("Virat Kohli")
                .foreignPlayer(false).basePrice(200).build();

        livePlayer = AuctionPlayer.builder().id(1L).auction(auction).player(player)
                .status(AuctionPlayerStatus.LIVE).orderNo(1).build();
    }

    private BidRequest request(long amount, String key) {
        return new BidRequest(1L, amount, key);
    }

    /** Common mocks for a request that reaches the later rules. */
    private void givenTeamAndLivePlayer() {
        when(teamRepository.findByOwnerEmail("owner1@test.com")).thenReturn(Optional.of(team));
        when(bidRepository.existsByIdempotencyKey(any())).thenReturn(false);
        when(auctionPlayerRepository.findById(1L)).thenReturn(Optional.of(livePlayer));
    }

    @Test
    void placeBid_acceptsValidBid_andSavesIt() {
        givenTeamAndLivePlayer();
        when(auctionPlayerRepository.countByAuctionIdAndSoldToTeamIdAndStatus(
                anyLong(), anyLong(), any())).thenReturn(0L);
        when(bidIncrementService.incrementFor(200)).thenReturn(20L);
        when(redisBidRepository.placeBid(1L, 1L, 200, 20)).thenReturn(1L);

        BidResponse response = bidService.placeBid("owner1@test.com", request(200, "bid-001"));

        assertEquals(200, response.amount());
        assertEquals(220, response.nextMinBid());
        assertEquals("Mumbai Kings", response.teamName());
        verify(bidRepository).save(any(Bid.class));
    }

    @Test
    void placeBid_throwsWhenUserHasNoTeam() {
        when(teamRepository.findByOwnerEmail("nobody@test.com")).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class,
                () -> bidService.placeBid("nobody@test.com", request(200, "bid-001")));
        verify(bidRepository, never()).save(any());
    }

    @Test
    void placeBid_throwsOnDuplicateIdempotencyKey() {
        when(teamRepository.findByOwnerEmail("owner1@test.com")).thenReturn(Optional.of(team));
        when(bidRepository.existsByIdempotencyKey("bid-001")).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bidService.placeBid("owner1@test.com", request(200, "bid-001")));

        assertEquals("Duplicate bid request", ex.getMessage());
        verify(bidRepository, never()).save(any());
    }

    @Test
    void placeBid_throwsWhenPlayerIsNotLive() {
        livePlayer.setStatus(AuctionPlayerStatus.PENDING);
        givenTeamAndLivePlayer();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bidService.placeBid("owner1@test.com", request(200, "bid-001")));

        assertEquals("Bidding is not open for this player", ex.getMessage());
    }

    @Test
    void placeBid_throwsWhenBudgetIsTooLow() {
        team.setRemainingBudget(100);
        givenTeamAndLivePlayer();

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bidService.placeBid("owner1@test.com", request(200, "bid-001")));

        assertTrue(ex.getMessage().startsWith("Not enough budget"));
        verify(redisBidRepository, never()).placeBid(anyLong(), anyLong(), anyLong(), anyLong());
        verify(bidRepository, never()).save(any());
    }

    @Test
    void placeBid_throwsWhenSquadIsFull() {
        team.setMaxSquad(2);
        givenTeamAndLivePlayer();
        when(auctionPlayerRepository.countByAuctionIdAndSoldToTeamIdAndStatus(
                anyLong(), anyLong(), any())).thenReturn(2L);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bidService.placeBid("owner1@test.com", request(200, "bid-001")));

        assertEquals("Your squad is full", ex.getMessage());
        verify(bidRepository, never()).save(any());
    }

    @Test
    void placeBid_throwsWhenForeignLimitReached() {
        livePlayer.getPlayer().setForeignPlayer(true);
        team.setMaxForeign(1);
        givenTeamAndLivePlayer();
        when(auctionPlayerRepository.countByAuctionIdAndSoldToTeamIdAndStatus(
                anyLong(), anyLong(), any())).thenReturn(0L);
        when(auctionPlayerRepository.countForeignBought(1L, 1L)).thenReturn(1L);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bidService.placeBid("owner1@test.com", request(200, "bid-001")));

        assertEquals("Foreign player limit reached", ex.getMessage());
        verify(bidRepository, never()).save(any());
    }

    @Test
    void placeBid_throwsWhenLuaSaysBidTooLow() {
        givenTeamAndLivePlayer();
        when(auctionPlayerRepository.countByAuctionIdAndSoldToTeamIdAndStatus(
                anyLong(), anyLong(), any())).thenReturn(0L);
        when(bidIncrementService.incrementFor(200)).thenReturn(20L);
        when(redisBidRepository.placeBid(1L, 1L, 200, 20)).thenReturn(-2L);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bidService.placeBid("owner1@test.com", request(200, "bid-001")));

        assertEquals("Bid is below the minimum bid", ex.getMessage());
        verify(bidRepository, never()).save(any());
    }

    @Test
    void placeBid_throwsWhenLuaSaysTimeIsOver() {
        givenTeamAndLivePlayer();
        when(auctionPlayerRepository.countByAuctionIdAndSoldToTeamIdAndStatus(
                anyLong(), anyLong(), any())).thenReturn(0L);
        when(bidIncrementService.incrementFor(200)).thenReturn(20L);
        when(redisBidRepository.placeBid(1L, 1L, 200, 20)).thenReturn(-4L);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> bidService.placeBid("owner1@test.com", request(200, "bid-001")));

        assertEquals("Bidding time is over", ex.getMessage());
    }
}