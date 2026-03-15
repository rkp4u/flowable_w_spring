package org.example.flowable.controller;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.runtime.ProcessInstance;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Step 7: Order Lifecycle REST controller.
 *
 * Endpoints for starting orders and querying status/history.
 * Task operations (list, claim, complete) are reused from LeaveRequestController —
 * Flowable's TaskService is process-agnostic.
 */
@RestController
@RequestMapping("/api/orders")
@RequiredArgsConstructor
public class OrderController {

    private final RuntimeService runtimeService;
    private final HistoryService historyService;

    /**
     * Start a new order process.
     *
     * Required: orderId, customerName, items, totalAmount
     * Optional simulation flags: simulatePaymentFailure, simulateOutOfStock
     */
    @PostMapping
    public Map<String, Object> startOrder(@RequestBody Map<String, Object> request) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("orderId", request.get("orderId"));
        variables.put("customerName", request.get("customerName"));
        variables.put("items", request.get("items"));
        variables.put("totalAmount", request.get("totalAmount"));

        // Simulation flags — control which path the process takes during testing
        variables.put("simulatePaymentFailure",
                Boolean.TRUE.equals(request.get("simulatePaymentFailure")));
        variables.put("simulateOutOfStock",
                Boolean.TRUE.equals(request.get("simulateOutOfStock")));

        ProcessInstance processInstance = runtimeService
                .startProcessInstanceByKey("orderProcess", variables);

        return Map.of(
                "processInstanceId", processInstance.getId(),
                "message", "Order process started for order: " + request.get("orderId")
        );
    }

    /**
     * Get current order status.
     * For running processes: returns live process variables.
     * For completed processes: falls back to HistoryService for final state.
     */
    @GetMapping("/{processInstanceId}/status")
    public Map<String, Object> getOrderStatus(@PathVariable String processInstanceId) {
        try {
            Map<String, Object> variables = runtimeService.getVariables(processInstanceId);
            Map<String, Object> result = new HashMap<>(variables);
            result.put("processInstanceId", processInstanceId);
            result.put("running", true);
            return result;
        } catch (Exception e) {
            // Process may have completed — check history
            HistoricProcessInstance historicProcess = historyService
                    .createHistoricProcessInstanceQuery()
                    .processInstanceId(processInstanceId)
                    .singleResult();

            if (historicProcess == null) {
                return Map.of("error", "Process instance not found: " + processInstanceId);
            }

            // For completed processes, return historic variables
            Map<String, Object> result = new HashMap<>();
            result.put("processInstanceId", processInstanceId);
            result.put("running", false);
            result.put("endTime", historicProcess.getEndTime().toString());
            result.put("durationInMillis", historicProcess.getDurationInMillis());

            // Retrieve final values of all process variables from history
            historyService.createHistoricVariableInstanceQuery()
                    .processInstanceId(processInstanceId)
                    .list()
                    .forEach(var -> result.put(var.getVariableName(), var.getValue()));

            return result;
        }
    }

    /**
     * Get order process history — shows all activities the process passed through.
     * Same pattern as the leave-request history endpoint.
     *
     * Proves which path was taken:
     * - Happy: start → validate → fork → payment + inventory → join → decision → prepare → ship → endCompleted
     * - Payment fail: start → validate → fork → payment + inventory → join → decision → paymentFail → endCancelled
     * - Backorder: start → validate → fork → payment + inventory → join → decision → backorder → endBackordered
     * - Escalated: start → validate → fork → payment + inventory → join → decision → prepare → escalate → endEscalated
     */
    @GetMapping("/{processInstanceId}/history")
    public Map<String, Object> getOrderHistory(@PathVariable String processInstanceId) {
        HistoricProcessInstance historicProcess = historyService
                .createHistoricProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();

        if (historicProcess == null) {
            return Map.of("error", "Process instance not found: " + processInstanceId);
        }

        List<HistoricActivityInstance> activities = historyService
                .createHistoricActivityInstanceQuery()
                .processInstanceId(processInstanceId)
                .orderByHistoricActivityInstanceStartTime().asc()
                .list();

        List<Map<String, Object>> activityList = activities.stream().map(activity -> {
            Map<String, Object> activityMap = new HashMap<>();
            activityMap.put("activityId", activity.getActivityId());
            activityMap.put("activityName", activity.getActivityName());
            activityMap.put("activityType", activity.getActivityType());
            activityMap.put("startTime", activity.getStartTime().toString());
            activityMap.put("endTime",
                    activity.getEndTime() != null ? activity.getEndTime().toString() : null);
            activityMap.put("durationInMillis", activity.getDurationInMillis());
            activityMap.put("assignee", activity.getAssignee());
            return activityMap;
        }).toList();

        Map<String, Object> result = new HashMap<>();
        result.put("processInstanceId", processInstanceId);
        result.put("processDefinitionId", historicProcess.getProcessDefinitionId());
        result.put("startTime", historicProcess.getStartTime().toString());
        result.put("endTime",
                historicProcess.getEndTime() != null
                        ? historicProcess.getEndTime().toString() : null);
        result.put("durationInMillis", historicProcess.getDurationInMillis());
        result.put("activities", activityList);

        return result;
    }
}
