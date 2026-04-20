package flashsale.repository;

import flashsale.entity.Inventory;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;

public interface InventoryRepository extends JpaRepository<Inventory, Long> {

    @Modifying
    @Query("""
        UPDATE Inventory i
        SET i.availableStock = i.availableStock - :qty
        WHERE i.product.id = :productId AND i.availableStock >= :qty
    """)
    int decreaseStock(
            @Param("productId") Long productId,
            @Param("qty") int qty
    );
}