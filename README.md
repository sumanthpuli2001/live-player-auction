# Live Player Auction

A real-time player auction backend built with Spring Boot. Team owners bid live on players; every screen updates instantly, and the system enforces budget, squad and foreign-player rules.

## Tech stack
Java 17, Spring Boot 4, Spring Security + JWT, Spring Data JPA, MySQL 8, Redis (Lua scripts), WebSocket (STOMP), Swagger (Springdoc), JUnit 5, Mockito

## How it works
1. Admin creates teams, players and an auction, and adds players to it.
2. Auctioneer/Admin starts the auction and opens one player at a time (a timer starts).
3. Team owners bid. Each bid is checked against the rules, then accepted atomically in Redis.
4. A bid in the last seconds extends the timer.
5. When time ends, a scheduler marks the player SOLD (or UNSOLD), reduces the winner's budget, and pushes the result to all screens.

## Architecture highlights
- **Atomic bidding with a Redis Lua script:** checks open status, time, minimum bid and same-team rule in one step, so two simultaneous bids can never both win.
- **Live state in Redis, results in MySQL:** fast bid handling, durable final results.
- **Idempotency keys:** a repeated request (double click) is rejected, never counted twice.
- **Scheduler:** closes expired players every second in a transaction (budget and result saved together).
- **Auto-extend:** a late bid adds time, done inside the Lua script.
- **WebSocket (STOMP):** `/topic/auction/{id}/bid` and `/topic/auction/{id}/result` push updates to every screen.
- **Role-based security:** ADMIN, AUCTIONEER, TEAM_OWNER via JWT.

## Bid rules
- Bid must be at least the minimum bid (increment: +5 lakh up to 1 crore, +10 lakh up to 2 crore, +20 lakh above).
- Bid cannot exceed the team's remaining budget.
- Squad size and foreign-player limits are enforced.
- A team cannot outbid itself.

## Main APIs
- `POST /auth/register`, `POST /auth/login`
- `/players`, `/teams` (CRUD, ADMIN writes)
- `POST /auctions`, `POST /auctions/{id}/players`, `POST /auctions/{id}/start`
- `POST /auctions/players/{id}/open`
- `POST /bids` (TEAM_OWNER)

## Run locally
1. Create MySQL database `live_player_auction`
2. Start Redis: `docker run -d --name redis -p 6379:6379 redis`
3. Set environment variable `DB_PASSWORD`
4. Run `LivePlayerAuctionApplication`
5. Swagger: http://localhost:8080/swagger-ui.html
6. Live demo page: http://localhost:8080/demo.html

## Demo
Open two browser windows on `/demo.html`, paste two different TEAM_OWNER tokens, open a player, and bid back and forth. Both windows update live and show the SOLD result.

## Tests
JUnit + Mockito unit tests for auth, team and bid rules.

## Roadmap
Kafka events (optional).


## Screenshots

### Admin window
![Admin](docs/admin.png)

### Team owner 1 (Mumbai Kings)
![Owner 1](docs/owner1.png)

### Team owner 2 (Chennai Stars)
![Owner 2](docs/owner2.png)


## Results APIs
- `GET /auctions/{auctionId}/results`: SOLD and UNSOLD players
- `GET /teams/{teamId}/squad`: players bought by a team and its remaining budget

## Run with Docker
```
docker compose up --build
```
The app runs on http://localhost:8080. The database starts empty.
ADMIN cannot be self-registered: register a user as TEAM_OWNER, then change the role in the database.

## Load test (k6)
With the app running and the test users created (`admin@test.com`, `owner1@test.com`, `owner2@test.com`):
```
docker run --rm -v "${PWD}/load-test:/scripts" grafana/k6 run /scripts/bid-test.js
```
The script expects the two owners to have user ids 2 and 3.

Local result (20 virtual users, 30 seconds):
- 1925 requests, 0 failed
- 100 bids accepted, 857 rejected (expected when bidders compete)
- p95 response time: 573 ms
- No two accepted bids had the same amount