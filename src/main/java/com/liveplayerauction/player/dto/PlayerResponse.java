package com.liveplayerauction.player.dto;

import com.liveplayerauction.player.Skill;

public record PlayerResponse(
        Long id,
        String name,
        String country,
        Skill skill,
        boolean foreignPlayer,
        long basePrice
) {
}