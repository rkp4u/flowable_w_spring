package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * Step 7: Non-interrupting boundary timer — shipping reminder.
 * Fires while prepareShipment user task is still active.
 * Runs in a parallel execution; the user task continues.
 */
@Slf4j
public class ShippingReminderDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("=== REMINDER: Shipping Timer Fired ===");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        String orderId = (String) execution.getVariable("orderId");

        log.info("[REMINDER] Order {} is still awaiting shipment preparation!", orderId);
        log.info("[SIMULATED] Notification sent to warehouse group: Please prepare order {} for shipping", orderId);

        execution.setVariable("shippingReminderSent", true);

        log.info("=== End: Shipping Reminder ===");
    }
}
