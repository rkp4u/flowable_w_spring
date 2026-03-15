package org.example.flowable.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Timer configuration — directly accessible from BPMN UEL expressions.
 *
 * Flowable's Spring Boot integration makes all Spring beans available to UEL.
 * In BPMN, use: ${timerConfig.reminderDuration}, ${timerConfig.shippingDeadlineDuration}, etc.
 *
 * Steps 1-6: Leave request timers
 * Step 7: Order shipping timers
 */
@Getter
@Setter
@Component("timerConfig")
@ConfigurationProperties(prefix = "app.timers")
public class TimerConfig {

    // --- Leave request timers (Steps 1-6) ---

    /** Non-interrupting reminder timer (ISO 8601 duration, e.g. PT1M) */
    private String reminderDuration = "PT1M";

    /** Interrupting auto-reject deadline timer (ISO 8601 duration, e.g. PT3M) */
    private String deadlineDuration = "PT3M";

    // --- Order shipping timers (Step 7) ---

    /** Non-interrupting shipping reminder timer (ISO 8601 duration) */
    private String shippingReminderDuration = "PT1M";

    /** Interrupting shipping deadline timer (ISO 8601 duration) */
    private String shippingDeadlineDuration = "PT3M";
}
