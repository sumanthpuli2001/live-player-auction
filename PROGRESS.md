# Live Player Auction - Progress

## Setup
- [x] Java 17, Maven, Git
- [x] Docker + Redis
- [x] MySQL 8 (port 3307), database live_player_auction

## Week 1
- [x] Prompt 1: Project setup
- [x] Prompt 2: Entities
- [x] Prompt 3: JWT security
- [x] Prompt 4: Team and player CRUD
- [x] Prompt 5: Exception handling and Swagger
- [x] Prompt 6: Basic tests

## Week 2
- [x] Redis setup
- [x] Auction and auction player entities
- [x] Start auction, open player (live state in Redis)
- [x] Lua script for atomic bids
- [x] Bid API with budget, squad and foreign rules
- [x] Tests for bid rules

## Week 3
- [x] Scheduler closes player (SOLD or UNSOLD), budget updated
- [x] Auto-extend timer in last 10 seconds
- [x] WebSocket live updates
- [x] Demo page
- [x] Second team to test two teams bidding live
- [ ] Final README with demo steps