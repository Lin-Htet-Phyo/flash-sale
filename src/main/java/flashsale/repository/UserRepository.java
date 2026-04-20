package flashsale.repository;

import flashsale.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.util.Optional;

public interface UserRepository extends JpaRepository<User, Long> {

    Optional<User> findByIdentifier(String identifier);

    boolean existsByIdentifier(String identifier);

    @Modifying
    @Query("""
            UPDATE User u
            SET u.balance = u.balance - :amount
            WHERE u.id = :userId AND u.balance >= :amount
            """)
    int deductBalance(@Param("userId") Long userId,
                      @Param("amount") BigDecimal amount);
}