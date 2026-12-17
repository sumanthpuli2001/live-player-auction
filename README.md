# Live Player Auction

Real-time player auction backend built with Spring Boot.

## Tech stack
Java 17, Spring Boot 4, Spring Security + JWT, Spring Data JPA, MySQL 8, Redis, Swagger (Springdoc), JUnit 5, Mockito

## Features so far
- Register and login with JWT, 3 roles: ADMIN, AUCTIONEER, TEAM_OWNER
- Player and team CRUD with pagination and role-based access
- Auction setup: create auction, add players, start auction, open a player for bidding
- Live bid state stored in Redis
- Clean global error handling
- Swagger UI with JWT authorize button
- Unit tests for auth and team services

## Run locally
1. Create MySQL database `live_player_auction`
2. Start Redis: `docker run -d --name redis -p 6379:6379 redis`
3. Set environment variable `DB_PASSWORD`
4. Run `LivePlayerAuctionApplication`
5. Open http://localhost:8080/swagger-ui.html

## Roadmap
- Week 2: Lua script for atomic bids, bid rules (budget, squad, foreign players)
- Week 3: WebSocket live updates, timer, auto-extend, demo page