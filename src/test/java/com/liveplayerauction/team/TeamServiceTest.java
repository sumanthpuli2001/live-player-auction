package com.liveplayerauction.team;

import com.liveplayerauction.team.dto.TeamRequest;
import com.liveplayerauction.team.dto.TeamResponse;
import com.liveplayerauction.user.Role;
import com.liveplayerauction.user.User;
import com.liveplayerauction.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.NoSuchElementException;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TeamServiceTest {

    @Mock
    private TeamRepository teamRepository;

    @Mock
    private UserRepository userRepository;

    @InjectMocks
    private TeamService teamService;

    private final TeamRequest request =
            new TeamRequest("Mumbai Kings", 2L, 10000, 25, 8);

    private User owner() {
        return User.builder().id(2L).name("Owner One")
                .email("owner1@test.com").role(Role.TEAM_OWNER).build();
    }

    @Test
    void create_setsRemainingBudgetEqualToTotalBudget() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(owner()));
        when(teamRepository.existsByOwnerId(2L)).thenReturn(false);
        when(teamRepository.save(any(Team.class))).thenAnswer(inv -> inv.getArgument(0));

        TeamResponse response = teamService.create(request);

        assertEquals("Mumbai Kings", response.name());
        assertEquals(10000, response.totalBudget());
        assertEquals(10000, response.remainingBudget());
        assertEquals("Owner One", response.ownerName());
    }

    @Test
    void create_throwsWhenOwnerAlreadyHasATeam() {
        when(userRepository.findById(2L)).thenReturn(Optional.of(owner()));
        when(teamRepository.existsByOwnerId(2L)).thenReturn(true);

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> teamService.create(request));

        assertEquals("This user already owns a team", ex.getMessage());
        verify(teamRepository, never()).save(any());
    }

    @Test
    void create_throwsWhenUserIsNotTeamOwner() {
        User admin = User.builder().id(2L).name("Admin")
                .email("admin@test.com").role(Role.ADMIN).build();
        when(userRepository.findById(2L)).thenReturn(Optional.of(admin));

        IllegalArgumentException ex = assertThrows(IllegalArgumentException.class,
                () -> teamService.create(request));

        assertEquals("User must have the TEAM_OWNER role", ex.getMessage());
        verify(teamRepository, never()).save(any());
    }

    @Test
    void create_throwsWhenOwnerNotFound() {
        when(userRepository.findById(2L)).thenReturn(Optional.empty());

        assertThrows(NoSuchElementException.class, () -> teamService.create(request));
    }

    @Test
    void update_keepsAmountAlreadySpent() {
        Team team = Team.builder().id(1L).name("Mumbai Kings").owner(owner())
                .totalBudget(10000).remainingBudget(7000)
                .maxSquad(25).maxForeign(8).build();

        when(teamRepository.findById(1L)).thenReturn(Optional.of(team));
        when(teamRepository.save(any(Team.class))).thenAnswer(inv -> inv.getArgument(0));

        TeamRequest bigger = new TeamRequest("Mumbai Kings", 2L, 12000, 25, 8);
        TeamResponse response = teamService.update(1L, bigger);

        // 3000 was already spent, so 12000 - 3000 = 9000 remains
        assertEquals(12000, response.totalBudget());
        assertEquals(9000, response.remainingBudget());
    }
}