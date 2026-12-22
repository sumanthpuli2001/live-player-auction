package com.liveplayerauction.auction;

import com.liveplayerauction.auction.dto.BidEvent;
import com.liveplayerauction.auction.dto.OpenEvent;
import com.liveplayerauction.auction.dto.ResultEvent;
import lombok.RequiredArgsConstructor;
import org.springframework.messaging.simp.SimpMessagingTemplate;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class AuctionEventPublisher {

    private final SimpMessagingTemplate messagingTemplate;

    public void publishBid(Long auctionId, BidEvent event) {
        messagingTemplate.convertAndSend("/topic/auction/" + auctionId + "/bid", event);
    }

    public void publishResult(Long auctionId, ResultEvent event) {
        messagingTemplate.convertAndSend("/topic/auction/" + auctionId + "/result", event);
    }
    public void publishOpen(Long auctionId, OpenEvent event) {
        messagingTemplate.convertAndSend("/topic/auction/" + auctionId + "/open", event);
    }
}