package com.liveplayerauction.player;

import com.liveplayerauction.player.dto.PlayerRequest;
import com.liveplayerauction.player.dto.PlayerResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class PlayerService {

    private final PlayerRepository playerRepository;

    public PlayerResponse create(PlayerRequest request) {
        Player player = new Player();
        applyRequest(player, request);
        return toResponse(playerRepository.save(player));
    }

    public Page<PlayerResponse> getAll(Pageable pageable) {
        return playerRepository.findAll(pageable).map(this::toResponse);
    }

    public PlayerResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    public PlayerResponse update(Long id, PlayerRequest request) {
        Player player = findOrThrow(id);
        applyRequest(player, request);
        return toResponse(playerRepository.save(player));
    }

    public void delete(Long id) {
        playerRepository.delete(findOrThrow(id));
    }

    private Player findOrThrow(Long id) {
        return playerRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Player not found with id " + id));
    }

    private void applyRequest(Player player, PlayerRequest request) {
        player.setName(request.name());
        player.setCountry(request.country());
        player.setSkill(request.skill());
        player.setForeignPlayer(request.foreignPlayer());
        player.setBasePrice(request.basePrice());
    }

    private PlayerResponse toResponse(Player p) {
        return new PlayerResponse(p.getId(), p.getName(), p.getCountry(),
                p.getSkill(), p.isForeignPlayer(), p.getBasePrice());
    }
}