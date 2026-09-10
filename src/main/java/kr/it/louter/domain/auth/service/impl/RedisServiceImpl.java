package kr.it.louter.domain.auth.service.impl;

import kr.it.louter.domain.auth.service.RedisService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Service
@RequiredArgsConstructor
public class RedisServiceImpl implements RedisService {
    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public void setRefreshToken(String key, String value, long duration) {
        redisTemplate.opsForValue().set(key, value, Duration.ofMillis(duration));
    }

    @Override
    public String getRefreshToken(String key) {
        return redisTemplate.opsForValue().get(key);
    }

    @Override
    public String getAndDelete(String key) {
        return redisTemplate.opsForValue().getAndDelete(key);
    }

    @Override
    public void deleteRefreshToken(String key) {
        redisTemplate.delete(key);
    }

    @Override
    public void addToBlacklist(String token, long expiration) {
        redisTemplate.opsForValue().set("blacklist:" + token, "logout", Duration.ofMillis(expiration));
    }

    @Override
    public boolean isBlacklisted(String token) {
        return redisTemplate.hasKey("blacklist:" + token);
    }

    @Override
    public long increment(String key, long duration) {
        Long count = redisTemplate.opsForValue().increment(key);

        if (count == null) {
            return Long.MAX_VALUE;
        }

        if (count == 1L) {
            redisTemplate.expire(key, Duration.ofMillis(duration));
        }
        return count;
    }
}
