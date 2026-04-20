package flashsale.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

import java.time.Duration;

@Slf4j
@Service
@RequiredArgsConstructor
public class RedisLockService {

    private final RedisTemplate<String, Object> redisTemplate;
    private static final String USER_LOCK_PREFIX = "lock:user:";

    public boolean lockUser(Long userId) {
        String key = USER_LOCK_PREFIX + userId;
        Boolean success = redisTemplate.opsForValue()
                .setIfAbsent(key, "LOCKED", Duration.ofSeconds(5)); // 5s safety timeout

        return Boolean.TRUE.equals(success);
    }

    public void unlockUser(Long userId) {
        String key = USER_LOCK_PREFIX + userId;
        redisTemplate.delete(key);
    }
}