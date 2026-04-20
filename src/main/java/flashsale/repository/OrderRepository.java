package flashsale.repository;

import flashsale.entity.Order;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;

public interface OrderRepository extends JpaRepository<Order, Long> {

    @Query("SELECT COUNT(o) > 0 FROM Order o WHERE o.user.id = :userId " +
            "AND o.product.id = :productId " +
            "AND o.orderDate >= :start AND o.orderDate <= :end")
    boolean existsToday(@Param("userId") Long userId,
                        @Param("productId") Long productId,
                        @Param("start") LocalDateTime start,
                        @Param("end") LocalDateTime end);
    boolean existsByUserIdAndOrderDate(Long user_id, LocalDateTime orderDate);

}