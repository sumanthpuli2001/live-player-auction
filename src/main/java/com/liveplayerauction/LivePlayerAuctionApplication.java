package com.liveplayerauction;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.scheduling.annotation.EnableScheduling;

@SpringBootApplication
@EnableScheduling
public class LivePlayerAuctionApplication {

	public static void main(String[] args) {
		SpringApplication.run(LivePlayerAuctionApplication.class, args);
	}
}