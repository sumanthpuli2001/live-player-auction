package com.liveplayerauction.auction;

import com.liveplayerauction.player.Player;
import com.liveplayerauction.team.Team;
import jakarta.persistence.*;
import lombok.*;

import java.time.Instant;

@Entity
@Table(name = "auction_players",
        uniqueConstraints = @UniqueConstraint(columnNames = {"auction_id", "player_id"}))
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class AuctionPlayer {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "auction_id")
    private Auction auction;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "player_id")
    private Player player;

    @Column(nullable = false)
    private int orderNo;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private AuctionPlayerStatus status;

    private Long soldPrice; // in lakhs, null until sold

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sold_to_team_id")
    private Team soldToTeam;

    private Instant endsAt; // when bidding closes, set when the player goes live
}