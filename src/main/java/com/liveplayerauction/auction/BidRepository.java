package com.liveplayerauction.auction;

import org.springframework.data.jpa.repository.JpaRepository;

public interface BidRepository extends JpaRepository<Bid, Long> {

    boolean existsByIdempotencyKey(String idempotencyKey);
}