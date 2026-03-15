package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * Step 6: Interrupting boundary timer — AUTO-REJECTION.
 *
 * Fires after PT3M (3 minutes), cancelling the approveTask.
 * Sets the same variables that a manual rejection would set,
 * so downstream logic can distinguish between manual and auto rejection
 * via the notificationType variable.
 */
@Slf4j
public class AutoRejectDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("=== AUTO-REJECT: Deadline Timer Fired ===");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        String employeeName = (String) execution.getVariable("employeeName");
        String reason = (String) execution.getVariable("reason");

        log.info("[AUTO-REJECTED] Leave request from {} for '{}' — approval deadline exceeded!", employeeName, reason);
        log.info("[SIMULATED] Email sent to {}: Your leave request has been auto-rejected due to no manager action within the deadline.", employeeName);

        // Set the same variables that manual rejection would set,
        // plus a distinctive notificationType for identification
        execution.setVariable("approved", false);
        execution.setVariable("comments", "Auto-rejected: approval deadline exceeded");
        execution.setVariable("notificationSent", true);
        execution.setVariable("notificationType", "AUTO_REJECTION");

        log.info("=== End: AUTO-REJECT ===");
    }
}
