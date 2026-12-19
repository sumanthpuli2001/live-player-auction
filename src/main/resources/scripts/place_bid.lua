-- KEYS[1] = live key
-- ARGV[1] = teamId, ARGV[2] = amount, ARGV[3] = increment, ARGV[4] = now (millis)
-- ARGV[5] = extend window (millis), ARGV[6] = extension (millis)
-- Returns: 1 accepted, -1 not open, -2 too low, -3 same team already highest, -4 time over
if redis.call('HGET', KEYS[1], 'status') ~= 'OPEN' then return -1 end
local endsAt = tonumber(redis.call('HGET', KEYS[1], 'endsAt'))
local now = tonumber(ARGV[4])
if now > endsAt then return -4 end
local minBid = tonumber(redis.call('HGET', KEYS[1], 'nextMinBid'))
if tonumber(ARGV[2]) < minBid then return -2 end
if redis.call('HGET', KEYS[1], 'highestTeamId') == ARGV[1] then return -3 end
redis.call('HSET', KEYS[1], 'highestBid', ARGV[2], 'highestTeamId', ARGV[1],
  'nextMinBid', tostring(tonumber(ARGV[2]) + tonumber(ARGV[3])))
if endsAt - now <= tonumber(ARGV[5]) then
  redis.call('HSET', KEYS[1], 'endsAt', tostring(now + tonumber(ARGV[6])))
end
return 1