package com.liveplayerauction.team;

import com.liveplayerauction.team.dto.TeamRequest;
import com.liveplayerauction.team.dto.TeamResponse;
import com.liveplayerauction.user.Role;
import com.liveplayerauction.user.User;
import com.liveplayerauction.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

@Service
@RequiredArgsConstructor
public class TeamService {

    private final TeamRepository teamRepository;
    private final UserRepository userRepository;

    @Transactional
    public TeamResponse create(TeamRequest request) {
        User owner = findOwnerOrThrow(request.ownerId());

        if (teamRepository.existsByOwnerId(owner.getId())) {
            throw new IllegalArgumentException("This user already owns a team");
        }

        Team team = new Team();
        team.setOwner(owner);
        team.setRemainingBudget(request.totalBudget());
        applyRequest(team, request);
        return toResponse(teamRepository.save(team));
    }

    @Transactional(readOnly = true)
    public Page<TeamResponse> getAll(Pageable pageable) {
        return teamRepository.findAll(pageable).map(this::toResponse);
    }

    @Transactional(readOnly = true)
    public TeamResponse getById(Long id) {
        return toResponse(findOrThrow(id));
    }

    @Transactional
    public TeamResponse update(Long id, TeamRequest request) {
        Team team = findOrThrow(id);

        if (!team.getOwner().getId().equals(request.ownerId())) {
            User newOwner = findOwnerOrThrow(request.ownerId());
            if (teamRepository.existsByOwnerId(newOwner.getId())) {
                throw new IllegalArgumentException("This user already owns a team");
            }
            team.setOwner(newOwner);
        }

        long spent = team.getTotalBudget() - team.getRemainingBudget();
        team.setRemainingBudget(request.totalBudget() - spent);
        applyRequest(team, request);
        return toResponse(teamRepository.save(team));
    }

    @Transactional
    public void delete(Long id) {
        teamRepository.delete(findOrThrow(id));
    }

    private Team findOrThrow(Long id) {
        return teamRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Team not found with id " + id));
    }

    private User findOwnerOrThrow(Long ownerId) {
        User owner = userRepository.findById(ownerId)
                .orElseThrow(() -> new NoSuchElementException("User not found with id " + ownerId));
        if (owner.getRole() != Role.TEAM_OWNER) {
            throw new IllegalArgumentException("User must have the TEAM_OWNER role");
        }
        return owner;
    }

    private void applyRequest(Team team, TeamRequest request) {
        team.setName(request.name());
        team.setTotalBudget(request.totalBudget());
        team.setMaxSquad(request.maxSquad());
        team.setMaxForeign(request.maxForeign());
    }

    private TeamResponse toResponse(Team t) {
        return new TeamResponse(t.getId(), t.getName(),
                t.getOwner().getId(), t.getOwner().getName(),
                t.getTotalBudget(), t.getRemainingBudget(),
                t.getMaxSquad(), t.getMaxForeign());
    }
    @Transactional(readOnly = true)
    public TeamResponse getByOwnerEmail(String email) {
        Team team = teamRepository.findByOwnerEmail(email)
                .orElseThrow(() -> new NoSuchElementException("You do not own a team"));
        return toResponse(team);
    }

}