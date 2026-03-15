package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * Step 7: Ships the order after warehouse preparation.
 * This is the happy-path terminal service task → endCompleted.
 */
@Slf4j
public class ShipOrderDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("=== Service Task: Ship Order ===");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        String orderId = (String) execution.getVariable("orderId");
        String customerName = (String) execution.getVariable("customerName");
        String items = (String) execution.getVariable("items");

        log.info("[SHIPPED] Order {} for {} has been shipped!", orderId, customerName);
        log.info("[SIMULATED] Shipping label created for items: {}", items);

        execution.setVariable("orderStatus", "COMPLETED");

        log.info("=== End: Ship Order ===");
    }
}
