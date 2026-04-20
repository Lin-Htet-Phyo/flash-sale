package flashsale.repository;

import flashsale.entity.FlashSaleItem;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface FlashSaleItemRepository extends JpaRepository<FlashSaleItem, Long> {

    @Query("""
        SELECT fsi FROM FlashSaleItem fsi
        JOIN fsi.flashSale fs
        WHERE fs.active = true
        AND fs.startTime <= :now
        AND fs.endTime >= :now
    """)
    List<FlashSaleItem> findActiveFlashSaleItems(@Param("now") java.time.LocalDateTime now);

    @Modifying
    @Query("""
        UPDATE FlashSaleItem f
        SET f.availableStock = f.availableStock - 1
        WHERE f.id = :id AND f.availableStock > 0
    """)
    int decreaseStock(@Param("id") Long id);
}