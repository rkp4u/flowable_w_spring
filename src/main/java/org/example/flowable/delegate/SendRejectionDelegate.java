package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * Step 5: Exclusive Gateway — REJECTED branch (default path).
 *
 * This delegate runs when the gateway takes the default path,
 * i.e. when {@code approved} is false or not set at all.
 */
@Slf4j
public class SendRejectionDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("=== REJECTED Branch ===");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        String employeeName = (String) execution.getVariable("employeeName");
        String reason = (String) execution.getVariable("reason");
        String comments = (String) execution.getVariable("comments");

        log.info("[REJECTED] Leave request for {} has been REJECTED", employeeName);
        log.info("[SIMULATED] Email sent to {}: Your leave request for '{}' has been rejected.", employeeName, reason);

        if (comments != null && !comments.isBlank()) {
            log.info("Manager comments: {}", comments);
        }

        // Record notification metadata as process variables
        execution.setVariable("notificationSent", true);
        execution.setVariable("notificationType", "REJECTION");

        log.info("=== End: REJECTED Branch ===");
    }
}
