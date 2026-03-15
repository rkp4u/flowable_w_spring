package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Slf4j
public class SendNotificationDelegate implements JavaDelegate {



    @Override
    public void execute(DelegateExecution execution) {
        log.info("--- Service Task: Send Notification ---");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        // Read process variables
        String employeeName = (String) execution.getVariable("employeeName");
        String reason = (String) execution.getVariable("reason");
        Boolean valid = (Boolean) execution.getVariable("valid");

        // Simulate sending a notification
        log.info("Sending notification to employee: {}", employeeName);
        log.info("Leave request reason: {}", reason);
        log.info("Request was valid: {}", valid);
        log.info("[SIMULATED] Email sent to {} -- Your leave request has been approved!", employeeName);

        // Set a process variable to record that notification was sent
        execution.setVariable("notificationSent", true);

        log.info("--- End: Send Notification ---");
    }
}
