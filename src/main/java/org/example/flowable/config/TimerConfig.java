package org.example.flowable.config;

import lombok.Getter;
import lombok.Setter;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.stereotype.Component;

/**
 * Step 6: Timer configuration — directly accessible from BPMN UEL expressions.
 *
 * Flowable's Spring Boot integration makes all Spring beans available to UEL.
 * In BPMN, use: ${timerConfig.reminderDuration} — no process variables needed.
 */
@Getter
@Setter
@Component("timerConfig")
@ConfigurationProperties(prefix = "app.leave-request")
public class TimerConfig {

    /** Non-interrupting reminder timer (ISO 8601 duration, e.g. PT1M) */
    private String reminderDuration = "PT1M";

    /** Interrupting auto-reject deadline timer (ISO 8601 duration, e.g. PT3M) */
    private String deadlineDuration = "PT3M";
}
