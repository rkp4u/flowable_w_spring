package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * Step 7: Parallel branch — checks inventory availability.
 *
 * Runs concurrently with ProcessPaymentDelegate via the parallel gateway fork.
 * Stock availability is controlled by the "simulateOutOfStock" process variable.
 */
@Slf4j
public class CheckInventoryDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("=== Parallel Branch: Check Inventory ===");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        String orderId = (String) execution.getVariable("orderId");
        String items = (String) execution.getVariable("items");
        Boolean simulateOutOfStock = (Boolean) execution.getVariable("simulateOutOfStock");

        log.info("Checking inventory for order {}: items={}", orderId, items);

        // Simulate stock check — controlled by request parameter for testing
        boolean stockAvailable = !Boolean.TRUE.equals(simulateOutOfStock);
        execution.setVariable("stockAvailable", stockAvailable);

        if (stockAvailable) {
            log.info("[INVENTORY] All items in stock for order {}", orderId);
        } else {
            log.warn("[INVENTORY] Items OUT OF STOCK for order {} (simulated)", orderId);
        }

        log.info("=== End: Check Inventory ===");
    }
}
