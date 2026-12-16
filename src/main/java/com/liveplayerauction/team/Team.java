package com.liveplayerauction.team;

import com.liveplayerauction.user.User;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "teams")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Team {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true)
    private String name;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "owner_id", nullable = false, unique = true)
    private User owner;

    @Column(nullable = false)
    private long totalBudget; // in lakhs

    @Column(nullable = false)
    private long remainingBudget; // in lakhs

    @Column(nullable = false)
    private int maxSquad;

    @Column(nullable = false)
    private int maxForeign;
}