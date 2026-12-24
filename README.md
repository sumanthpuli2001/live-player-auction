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