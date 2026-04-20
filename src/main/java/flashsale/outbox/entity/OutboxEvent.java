package flashsale.outbox.entity;

import flashsale.entity.BaseEntity;
import jakarta.persistence.*;
import lombok.*;

@Entity
@Table(name = "outbox_events")
@Getter
@Setter
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OutboxEvent extends BaseEntity {

    private String eventType;

    @Column(columnDefinition = "TEXT")
    private String payload;

    private boolean processed = false;
}