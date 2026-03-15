package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * Step 7: Validates order data at the start of the order lifecycle.
 * Sets orderValid=true/false (process continues regardless, for learning purposes).
 */
@Slf4j
public class ValidateOrderDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("--- Service Task: Validate Order ---");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        String orderId = (String) execution.getVariable("orderId");
        String customerName = (String) execution.getVariable("customerName");
        String items = (String) execution.getVariable("items");
        Number totalAmount = (Number) execution.getVariable("totalAmount");

        log.info("Order ID: {}", orderId);
        log.info("Customer: {}", customerName);
        log.info("Items: {}", items);
        log.info("Total Amount: {}", totalAmount);

        boolean valid = true;
        if (orderId == null || orderId.isBlank()) {
            log.warn("Validation FAILED: orderId is missing");
            valid = false;
        }
        if (customerName == null || customerName.isBlank()) {
            log.warn("Validation FAILED: customerName is missing");
            valid = false;
        }
        if (items == null || items.isBlank()) {
            log.warn("Validation FAILED: items is missing");
            valid = false;
        }
        if (totalAmount == null || totalAmount.doubleValue() <= 0) {
            log.warn("Validation FAILED: totalAmount must be positive");
            valid = false;
        }

        execution.setVariable("orderValid", valid);
        log.info("Validation {}", valid ? "PASSED" : "FAILED (process continues for learning)");
        log.info("--- End: Validate Order ---");
    }
}
