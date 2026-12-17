# Live Player Auction

Real-time player auction backend built with Spring Boot.

## Tech stack
Java 17, Spring Boot 4, Spring Security + JWT, Spring Data JPA, MySQL 8, Swagger (Springdoc), JUnit 5, Mockito

## Features so far
- Register and login with JWT, 3 roles: ADMIN, AUCTIONEER, TEAM_OWNER
- Player and team CRUD with pagination and role-based access
- Clean global error handling
- Swagger UI with JWT authorize button
- Unit tests for auth and team services

## Run locally
1. Create MySQL database `live_player_auction`
2. Set environment variable `DB_PASSWORD`
3. Run `LivePlayerAuctionApplication`
4. Open http://localhost:8080/swagger-ui.html

## Roadmap
- Week 2: auction, Redis live bidding with Lua script, bid rules
- Week 3: WebSocket live updates, timer, auto-extend, demo page