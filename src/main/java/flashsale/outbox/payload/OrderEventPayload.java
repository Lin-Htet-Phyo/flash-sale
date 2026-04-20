package flashsale.outbox.payload;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderEventPayload {
    private Long orderId;
    private Long userId;
    private Long productId;
}