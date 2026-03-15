package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * Step 7: Interrupting boundary timer — shipping deadline exceeded.
 * Cancels the prepareShipment user task and escalates.
 */
@Slf4j
public class EscalateShipmentDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("=== ESCALATED: Shipping Deadline Exceeded ===");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        String orderId = (String) execution.getVariable("orderId");
        String customerName = (String) execution.getVariable("customerName");

        log.info("[ESCALATED] Order {} shipping deadline exceeded — escalating!", orderId);
        log.info("[SIMULATED] Alert sent to management: Order {} for {} was not shipped on time", orderId, customerName);

        execution.setVariable("orderStatus", "ESCALATED");
        execution.setVariable("escalationReason", "Shipping deadline exceeded");

        log.info("=== End: Escalation ===");
    }
}
