package org.example.flowable.delegate;

import lombok.extern.slf4j.Slf4j;
import org.flowable.engine.delegate.DelegateExecution;
import org.flowable.engine.delegate.JavaDelegate;

/**
 * Step 7: Parallel branch — processes payment.
 *
 * Runs concurrently with CheckInventoryDelegate via the parallel gateway fork.
 * Payment success/failure is controlled by the "simulatePaymentFailure" process variable.
 */
@Slf4j
public class ProcessPaymentDelegate implements JavaDelegate {

    @Override
    public void execute(DelegateExecution execution) {
        log.info("=== Parallel Branch: Process Payment ===");
        log.info("Process Instance ID: {}", execution.getProcessInstanceId());

        String orderId = (String) execution.getVariable("orderId");
        Number totalAmount = (Number) execution.getVariable("totalAmount");
        Boolean simulatePaymentFailure = (Boolean) execution.getVariable("simulatePaymentFailure");

        log.info("Processing payment of {} for order {}", totalAmount, orderId);

        // Simulate payment — controlled by request parameter for testing
        boolean paymentSuccess = !Boolean.TRUE.equals(simulatePaymentFailure);
        execution.setVariable("paymentSuccess", paymentSuccess);

        if (paymentSuccess) {
            log.info("[PAYMENT] Payment of {} processed successfully", totalAmount);
        } else {
            log.warn("[PAYMENT] Payment FAILED for order {} (simulated failure)", orderId);
        }

        log.info("=== End: Process Payment ===");
    }
}
