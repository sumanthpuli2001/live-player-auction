package com.liveplayerauction.auction;

import org.springframework.stereotype.Service;

@Service
public class BidIncrementService {

    /** Returns the increment (in lakhs) to add on top of the current price. */
    public long incrementFor(long currentPrice) {
        if (currentPrice < 100) {
            return 5;
        }
        if (currentPrice < 200) {
            return 10;
        }
        return 20;
    }
}