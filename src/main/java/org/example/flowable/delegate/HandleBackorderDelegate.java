package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * Step 7: Handles out-of-stock scenario — places the order on backorder.
 * Exclusive gateway default path routes here when payment succeeded but stock is unavailable.
 */
@Slf4j
public class HandleBackorderDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("=== BACKORDERED: Out of Stock ===");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        String orderId = (String) execution.getVariable("orderId");
        String customerName = (String) execution.getVariable("customerName");
        String items = (String) execution.getVariable("items");

        log.info("[BACKORDERED] Order {} placed on backorder — items unavailable: {}", orderId, items);
        log.info("[SIMULATED] Email sent to {}: Your order is on backorder. We'll notify you when items are available.", customerName);

        execution.setVariable("orderStatus", "BACKORDERED");

        log.info("=== End: Backorder ===");
    }
}
