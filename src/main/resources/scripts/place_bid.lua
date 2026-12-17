-- KEYS[1] = live key
-- ARGV[1] = teamId, ARGV[2] = amount, ARGV[3] = increment, ARGV[4] = now (millis)
-- Returns: 1 accepted, -1 not open, -2 too low, -3 same team already highest, -4 time over
if redis.call('HGET', KEYS[1], 'status') ~= 'OPEN' then return -1 end
if tonumber(ARGV[4]) > tonumber(redis.call('HGET', KEYS[1], 'endsAt')) then return -4 end
local minBid = tonumber(redis.call('HGET', KEYS[1], 'nextMinBid'))
if tonumber(ARGV[2]) < minBid then return -2 end
if redis.call('HGET', KEYS[1], 'highestTeamId') == ARGV[1] then return -3 end
redis.call('HSET', KEYS[1], 'highestBid', ARGV[2], 'highestTeamId', ARGV[1],
  'nextMinBid', tostring(tonumber(ARGV[2]) + tonumber(ARGV[3])))
return 1