package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * Step 6: Non-interrupting boundary timer — REMINDER.
 *
 * Fires after PT1M (1 minute) while the approveTask is still active.
 * This runs in a parallel execution; the user task continues.
 */
@Slf4j
public class SendReminderDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("=== REMINDER Timer Fired ===");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        String employeeName = (String) execution.getVariable("employeeName");
        String reason = (String) execution.getVariable("reason");

        log.info("[REMINDER] Leave request from {} for '{}' is still pending approval!", employeeName, reason);
        log.info("[SIMULATED] Email sent to managers group: Please review the pending leave request from {}", employeeName);

        // Record that a reminder was sent (visible in process variables and history)
        execution.setVariable("reminderSent", true);

        log.info("=== End: REMINDER Timer ===");
    }
}
