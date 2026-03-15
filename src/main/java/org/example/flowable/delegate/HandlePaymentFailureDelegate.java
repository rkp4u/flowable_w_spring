package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * Step 7: Handles payment failure — cancels the order.
 * Exclusive gateway routes here when paymentSuccess == false.
 */
@Slf4j
public class HandlePaymentFailureDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("=== CANCELLED: Payment Failure ===");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        String orderId = (String) execution.getVariable("orderId");
        String customerName = (String) execution.getVariable("customerName");

        log.info("[CANCELLED] Order {} cancelled due to payment failure", orderId);
        log.info("[SIMULATED] Email sent to {}: Your order could not be processed due to payment failure.", customerName);

        execution.setVariable("orderStatus", "CANCELLED");
        execution.setVariable("cancellationReason", "Payment failed");

        log.info("=== End: Payment Failure ===");
    }
}
