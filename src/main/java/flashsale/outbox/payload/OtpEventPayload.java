package flashsale.outbox.payload;

import lombok.*;

@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OtpEventPayload {
    private String target;
    private String code;
}