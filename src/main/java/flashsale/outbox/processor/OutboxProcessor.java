package flashsale.outbox.processor;

import flashsale.outbox.entity.OutboxEvent;
import flashsale.outbox.repository.OutboxRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.util.List;

@Slf4j
@Component
@RequiredArgsConstructor
public class OutboxProcessor {

    private final OutboxRepository outboxRepository;

    @Scheduled(fixedDelay = 5000)
    public void process() {

        List<OutboxEvent> events = outboxRepository.findByProcessedFalse();

        for (OutboxEvent event : events) {

            try {
                log.info("Processing event: {}", event.getPayload());

                event.setProcessed(true);
                outboxRepository.save(event);

            } catch (Exception e) {
                log.error("Failed to process event {}", event.getId(), e);
            }
        }
    }
}