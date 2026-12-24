import http from 'k6/http';
import { sleep } from 'k6';
import { Counter } from 'k6/metrics';

const BASE = 'http://host.docker.internal:8080';
const accepted = new Counter('bids_accepted');
const rejected = new Counter('bids_rejected');
const serverErrors = new Counter('server_errors');

export const options = { vus: 20, duration: '30s' };

// 201 and 400 are both normal answers to a bid
http.setResponseCallback(http.expectedStatuses({ min: 200, max: 299 }, 400));

function params(token) {
    const headers = { 'Content-Type': 'application/json' };
    if (token) headers.Authorization = `Bearer ${token}`;
    return { headers };
}

function post(path, body, token) {
    return http.post(`${BASE}${path}`, body ? JSON.stringify(body) : null, params(token));
}

function login(email, password) {
    return post('/auth/login', { email, password }).json('token');
}

// runs once: prepares a live player
export function setup() {
    const admin = login('admin@test.com', 'admin123');
    const owners = [login('owner1@test.com', 'owner123'), login('owner2@test.com', 'owner123')];

    // create the two teams (400 just means they already exist)
    ['Mumbai Kings', 'Chennai Stars'].forEach((name, i) => {
        post('/teams', { name, ownerId: i + 2, totalBudget: 1000000, maxSquad: 25, maxForeign: 8 }, admin);
    });

    const playerId = post('/players', { name: 'Load Test Player', country: 'India',
        skill: http.get(`${BASE}/v3/api-docs`).json('components.schemas.PlayerRequest.properties.skill.enum.0'),
        foreignPlayer: false, basePrice: 200 }, admin).json('id');
    const auctionId = post('/auctions', { name: 'Load Test' }, admin).json('id');
    const auctionPlayerId = post(`/auctions/${auctionId}/players`, { playerId }, admin).json('id');
    post(`/auctions/${auctionId}/start`, null, admin);
    const opened = post(`/auctions/players/${auctionPlayerId}/open`, null, admin);
    if (opened.status !== 200) throw new Error(`Could not open player: ${opened.body}`);

    return { owners, auctionPlayerId };
}

// runs again and again for every virtual bidder
export default function (data) {
    const token = data.owners[__VU % 2];
    const live = http.get(`${BASE}/auctions/players/${data.auctionPlayerId}/live`, params(token));
    const res = post('/bids', {
        auctionPlayerId: data.auctionPlayerId,
        amount: live.json('nextMinBid'),
        idempotencyKey: `${__VU}-${__ITER}-${Date.now()}`,
    }, token);

    if (res.status === 201) accepted.add(1);
    else if (res.status === 400) rejected.add(1);
    else serverErrors.add(1);

    sleep(0.1);
}