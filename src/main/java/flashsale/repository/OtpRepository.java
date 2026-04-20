package flashsale.repository;

import flashsale.entity.Otp;
import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDateTime;
import java.util.Optional;

public interface OtpRepository extends JpaRepository<Otp, Long> {

    Optional<Otp> findTopByTargetAndUsedFalseAndExpiredAtAfterOrderByCreatedAtDesc(
            String target,
            LocalDateTime now
    );

}