-- KEYS[1] is the product key, e.g., "item_1"
local stock = tonumber(redis.call('get', KEYS[1]))

if stock and stock > 0 then
    redis.call('decr', KEYS[1])
    return 1 -- Success: Item reserved
else
    return 0 -- Fail: Sold out
end