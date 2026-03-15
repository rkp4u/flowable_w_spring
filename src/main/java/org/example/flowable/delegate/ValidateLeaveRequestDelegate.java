package org.example.flowable.delegate;

import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ValidateLeaveRequestDelegate implements JavaDelegate {

    private static final Logger logger = LoggerFactory.getLogger(ValidateLeaveRequestDelegate.class);

    @Override
    public void execute(DelegateExecution execution) {
        logger.info("--- Service Task: Validate Leave Request ---");
        logger.info("Process Instance ID: {}", execution.getProcessInstanceId());

        // Read process variables (set by the controller when starting the process)
        String employeeName = (String) execution.getVariable("employeeName");
        String reason = (String) execution.getVariable("reason");

        logger.info("Employee Name: {}", employeeName);
        logger.info("Reason: {}", reason);

        // Validate
        boolean valid = true;
        if (employeeName == null || employeeName.isBlank()) {
            logger.warn("Validation FAILED: employeeName is missing");
            valid = false;
        }
        if (reason == null || reason.isBlank()) {
            logger.warn("Validation FAILED: reason is missing");
            valid = false;
        }

        // Write result back as a process variable
        execution.setVariable("valid", valid);

        if (valid) {
            logger.info("Validation PASSED -- request is valid");
        } else {
            logger.warn("Validation FAILED -- request is invalid (process continues for learning purposes)");
        }

        logger.info("--- End: Validate Leave Request ---");
    }
}
