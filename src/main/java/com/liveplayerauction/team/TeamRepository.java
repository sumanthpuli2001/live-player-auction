package com.liveplayerauction.team;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface TeamRepository extends JpaRepository<Team, Long> {
    boolean existsByOwnerId(Long ownerId);

    Optional<Team> findByOwnerEmail(String email);
}