package com.liveplayerauction.auction;

import lombok.RequiredArgsConstructor;
import org.springframework.core.io.ClassPathResource;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Map;

@Repository
@RequiredArgsConstructor
public class RedisBidRepository {

    private final StringRedisTemplate redis;

    private final DefaultRedisScript<Long> placeBidScript = buildScript();

    private static DefaultRedisScript<Long> buildScript() {
        DefaultRedisScript<Long> script = new DefaultRedisScript<>();
        script.setLocation(new ClassPathResource("scripts/place_bid.lua"));
        script.setResultType(Long.class);
        return script;
    }

    private String key(Long auctionPlayerId) {
        return "auction:live:" + auctionPlayerId;
    }

    /** Put a player live: bidding is OPEN, no bids yet. */
    public void open(Long auctionPlayerId, long basePrice, long endsAtMillis) {
        redis.opsForHash().putAll(key(auctionPlayerId), Map.of(
                "status", "OPEN",
                "highestBid", "0",
                "highestTeamId", "0",
                "nextMinBid", String.valueOf(basePrice),
                "endsAt", String.valueOf(endsAtMillis)
        ));
    }

    /** Read the current live state, or null if this player is not live. */
    public LiveBidState get(Long auctionPlayerId) {
        Map<Object, Object> m = redis.opsForHash().entries(key(auctionPlayerId));
        if (m.isEmpty()) {
            return null;
        }
        return new LiveBidState(
                auctionPlayerId,
                (String) m.get("status"),
                Long.parseLong((String) m.get("highestBid")),
                Long.parseLong((String) m.get("highestTeamId")),
                Long.parseLong((String) m.get("nextMinBid")),
                Long.parseLong((String) m.get("endsAt")));
    }

    /** Returns 1 if accepted, or a negative code explaining why it was rejected. */
    private static final long EXTEND_WINDOW_MILLIS = 10_000; // last 10 seconds
    private static final long EXTENSION_MILLIS = 30_000;      // add 30 seconds

    /** Returns 1 if accepted, or a negative code explaining why it was rejected. */
    public long placeBid(Long auctionPlayerId, Long teamId, long amount, long increment) {
        Long result = redis.execute(placeBidScript, List.of(key(auctionPlayerId)),
                String.valueOf(teamId), String.valueOf(amount),
                String.valueOf(increment), String.valueOf(System.currentTimeMillis()),
                String.valueOf(EXTEND_WINDOW_MILLIS), String.valueOf(EXTENSION_MILLIS));
        if (result == null) {
            return -1L;
        }
        return result;
    }

    /** Stop accepting bids. */
    public void close(Long auctionPlayerId) {
        redis.opsForHash().put(key(auctionPlayerId), "status", "CLOSED");
    }

    /** Remove the live state after the result is saved to the database. */
    public void delete(Long auctionPlayerId) {
        redis.delete(key(auctionPlayerId));
    }
}