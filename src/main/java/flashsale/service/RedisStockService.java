package flashsale.service;

import lombok.RequiredArgsConstructor;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class RedisStockService {

    private final RedisTemplate<String, Object> redisTemplate;

    private String key(Long itemId) {
        return "flashsale:stock:" + itemId;
    }

    public void preload(Long itemId, int stock) {
        redisTemplate.opsForValue().set(key(itemId), stock);
    }

    public boolean tryDecrease(Long itemId) {
        String key = key(itemId);

        Long remaining = redisTemplate.opsForValue().decrement(key);

        if (remaining == null || remaining < 0) {
            redisTemplate.opsForValue().increment(key); // 🔥 FIX
            return false;
        }

        return true;
    }

    public void rollback(Long itemId) {
        redisTemplate.opsForValue().increment(key(itemId));
    }
}
