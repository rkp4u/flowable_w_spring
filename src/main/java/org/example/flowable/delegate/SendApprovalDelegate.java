package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * Step 5: Exclusive Gateway — APPROVED branch.
 *
 * This delegate runs only when the exclusive gateway condition
 * {@code ${approved == true}} is satisfied.
 */
@Slf4j
public class SendApprovalDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("=== APPROVED Branch ===");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        String employeeName = (String) execution.getVariable("employeeName");
        String reason = (String) execution.getVariable("reason");
        String comments = (String) execution.getVariable("comments");

        log.info("[APPROVED] Leave request for {} has been APPROVED", employeeName);
        log.info("[SIMULATED] Email sent to {}: Your leave request for '{}' has been approved!", employeeName, reason);

        if (comments != null && !comments.isBlank()) {
            log.info("Manager comments: {}", comments);
        }

        // Record notification metadata as process variables
        execution.setVariable("notificationSent", true);
        execution.setVariable("notificationType", "APPROVAL");

        log.info("=== End: APPROVED Branch ===");
    }
}
