package flashsale.dto.response;

import flashsale.enums.UserStatus;
import lombok.Getter;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDateTime;

@Getter
@Setter
public class UserResponse {

    private Long id;
    private String name;
    private String identifier;
    private boolean verified;
    private BigDecimal balance;
    private UserStatus status;
    private LocalDateTime createdAt;
}