package flashsale.comp;

import flashsale.entity.FlashSaleItem;
import flashsale.repository.FlashSaleItemRepository;
import flashsale.service.RedisStockService;
import lombok.RequiredArgsConstructor;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;
import java.util.List;

@Component
@RequiredArgsConstructor
public class StockPreloader {

    private final FlashSaleItemRepository repository;
    private final RedisStockService redisStockService;

    @Scheduled(fixedDelay = 60000)
    public void preload() {
        List<FlashSaleItem> items =
                repository.findActiveFlashSaleItems(LocalDateTime.now());

        for (FlashSaleItem item : items) {
            redisStockService.preload(item.getId(), item.getAvailableStock());
        }
    }
}
