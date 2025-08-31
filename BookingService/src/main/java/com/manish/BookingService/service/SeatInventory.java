package com.manish.BookingService.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Component;

import java.util.Collections;

@Component
@RequiredArgsConstructor
public class SeatInventory {
    private final StringRedisTemplate redis;

    private static final String RESERVE_LUA = """
        local key = KEYS[1]
        local want = tonumber(ARGV[1])
        local available = tonumber(redis.call('GET', key) or '0')
        if available >= want then
            redis.call('DECRBY', key, want)
            return 1
        else
            return 0
        end
        """;

    public boolean tryReserve(Long eventId, int seats) {
        String key = "event:available:" + eventId;
        DefaultRedisScript<Long> script = new DefaultRedisScript<>(RESERVE_LUA, Long.class);

        Long ok = redis.execute(script, Collections.singletonList(key), String.valueOf(seats));

        return ok == 1L;
    }

    public void release(Long eventId, int seats) {
        String key = "event:available:" + eventId;
        redis.opsForValue().increment(key, seats);
    }
}
