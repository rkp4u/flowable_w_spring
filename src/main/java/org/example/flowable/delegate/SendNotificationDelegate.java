package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

@Slf4j
public class SendNotificationDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("--- Service Task: Send Notification ---");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        // Read process variables
        String employeeName = (String) execution.getVariable("employeeName");
        String reason = (String) execution.getVariable("reason");
        Boolean approved = (Boolean) execution.getVariable("approved");
        String comments = (String) execution.getVariable("comments");

        // Step 4: Different notification based on approval decision
        if (Boolean.TRUE.equals(approved)) {
            log.info("[APPROVED] Leave request for {} has been APPROVED", employeeName);
            log.info("[SIMULATED] Email sent to {}: Your leave request for '{}' has been approved!", employeeName, reason);
        } else if (Boolean.FALSE.equals(approved)) {
            log.info("[REJECTED] Leave request for {} has been REJECTED", employeeName);
            log.info("[SIMULATED] Email sent to {}: Your leave request for '{}' has been rejected.", employeeName, reason);
        } else {
            // Backward compatibility: if "approved" variable is not set
            log.info("[NO DECISION] Leave request completed without explicit approval/rejection");
            log.info("[SIMULATED] Email sent to {}: Your leave request has been processed.", employeeName);
        }

        if (comments != null && !comments.isBlank()) {
            log.info("Manager comments: {}", comments);
        }

        // Set a process variable to record that notification was sent
        execution.setVariable("notificationSent", true);

        log.info("--- End: Send Notification ---");
    }
}
