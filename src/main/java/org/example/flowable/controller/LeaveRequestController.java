package org.example.flowable.controller;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.HistoryService;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
import org.flowable.engine.history.HistoricActivityInstance;
import org.flowable.engine.history.HistoricProcessInstance;
import org.flowable.engine.runtime.ProcessInstance;
import org.flowable.task.api.Task;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class LeaveRequestController {

    private final RuntimeService runtimeService;
    private final TaskService taskService;
    private final HistoryService historyService;

    @PostMapping("/leave-request")
    public Map<String, String> startLeaveRequest(@RequestBody Map<String, String> request) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("employeeName", request.get("employeeName"));
        variables.put("reason", request.get("reason"));

        // Timer durations are read directly by the BPMN via Spring bean "timerConfig"
        // — no need to pass them as process variables

        ProcessInstance processInstance = runtimeService.startProcessInstanceByKey("leaveRequest", variables);

        return Map.of(
                "processInstanceId", processInstance.getId(),
                "message", "Leave request submitted. Task assigned to 'managers' candidate group."
        );
    }

    // Returns tasks that are directly assigned (already claimed) to this user
    @GetMapping("/tasks")
    public List<Map<String, String>> getTasks(@RequestParam String assignee) {
        List<Task> tasks = taskService.createTaskQuery()
                .taskAssignee(assignee)
                .list();

        return tasks.stream().map(task -> Map.of(
                "taskId", task.getId(),
                "taskName", task.getName(),
                "processInstanceId", task.getProcessInstanceId(),
                "assignee", task.getAssignee()
        )).toList();
    }

    // Step 4: List unclaimed tasks for a specific user (auto-resolves their groups)
    @GetMapping("/tasks/user")
    public List<Map<String, String>> getUserCandidateTasks(@RequestParam String userId) {
        List<Task> tasks = taskService.createTaskQuery()
                .taskCandidateUser(userId)
                .list();

        return tasks.stream().map(task -> {
            Map<String, String> taskMap = new HashMap<>();
            taskMap.put("taskId", task.getId());
            taskMap.put("taskName", task.getName());
            taskMap.put("processInstanceId", task.getProcessInstanceId());
            taskMap.put("assignee", task.getAssignee() != null ? task.getAssignee() : "UNCLAIMED");
            return taskMap;
        }).toList();
    }

    // Step 4: List unclaimed tasks available to a candidate group
    @GetMapping("/tasks/group")
    public List<Map<String, String>> getGroupTasks(@RequestParam String group) {
        List<Task> tasks = taskService.createTaskQuery()
                .taskCandidateGroup(group)
                .list();

        return tasks.stream().map(task -> {
            Map<String, String> taskMap = new HashMap<>();
            taskMap.put("taskId", task.getId());
            taskMap.put("taskName", task.getName());
            taskMap.put("processInstanceId", task.getProcessInstanceId());
            taskMap.put("candidateGroup", group);
            taskMap.put("assignee", task.getAssignee() != null ? task.getAssignee() : "UNCLAIMED");
            return taskMap;
        }).toList();
    }

    // Step 4: Claim a task from the candidate group
    @PostMapping("/tasks/{taskId}/claim")
    public Map<String, String> claimTask(@PathVariable String taskId, @RequestParam String userId) {
        taskService.claim(taskId, userId);
        return Map.of(
                "message", "Task claimed by " + userId,
                "taskId", taskId,
                "assignee", userId
        );
    }

    // Step 4: Release a task back to the candidate group
    @PostMapping("/tasks/{taskId}/unclaim")
    public Map<String, String> unclaimTask(@PathVariable String taskId) {
        taskService.unclaim(taskId);
        return Map.of(
                "message", "Task released back to candidate group",
                "taskId", taskId
        );
    }

    // Step 4: Complete a task with optional variables (approved, comments)
    @PostMapping("/tasks/{taskId}/complete")
    public Map<String, String> completeTask(
            @PathVariable String taskId,
            @RequestBody(required = false) Map<String, Object> variables) {

        if (variables != null && !variables.isEmpty()) {
            taskService.complete(taskId, variables);
        } else {
            taskService.complete(taskId);
        }

        return Map.of("message", "Task completed successfully");
    }

    @GetMapping("/process/{processInstanceId}/variables")
    public Map<String, Object> getProcessVariables(@PathVariable String processInstanceId) {
        return runtimeService.getVariables(processInstanceId);
    }

    /**
     * Step 6: Process history — shows all completed activities for a process instance.
     * Works for both running and finished processes (uses HistoryService, not RuntimeService).
     *
     * This proves which path was taken through the BPMN:
     * - Normal approve: startEvent → validateRequest → approveTask → approvalGateway → sendApproval → endEvent
     * - Normal reject:  startEvent → validateRequest → approveTask → approvalGateway → sendRejection → endEvent
     * - Auto-reject:    startEvent → validateRequest → approveTask → autoReject → endEvent
     *                   (plus: reminderTimer → sendReminder → reminderEnd, if reminder fired)
     */
    @GetMapping("/process/{processInstanceId}/history")
    public Map<String, Object> getProcessHistory(@PathVariable String processInstanceId) {

        // Get the historic process instance (works for both active and completed processes)
        HistoricProcessInstance historicProcess = historyService.createHistoricProcessInstanceQuery()
                .processInstanceId(processInstanceId)
                .singleResult();

        if (historicProcess == null) {
            return Map.of("error", "Process instance not found: " + processInstanceId);
        }

        // Get all completed activities, ordered by start time
        List<HistoricActivityInstance> activities = historyService.createHistoricActivityInstanceQuery()
                .processInstanceId(processInstanceId)
                .orderByHistoricActivityInstanceStartTime().asc()
                .list();

        List<Map<String, Object>> activityList = activities.stream().map(activity -> {
            Map<String, Object> activityMap = new HashMap<>();
            activityMap.put("activityId", activity.getActivityId());
            activityMap.put("activityName", activity.getActivityName());
            activityMap.put("activityType", activity.getActivityType());
            activityMap.put("startTime", activity.getStartTime().toString());
            activityMap.put("endTime", activity.getEndTime() != null ? activity.getEndTime().toString() : null);
            activityMap.put("durationInMillis", activity.getDurationInMillis());
            activityMap.put("assignee", activity.getAssignee());
            return activityMap;
        }).toList();

        Map<String, Object> result = new HashMap<>();
        result.put("processInstanceId", processInstanceId);
        result.put("processDefinitionId", historicProcess.getProcessDefinitionId());
        result.put("startTime", historicProcess.getStartTime().toString());
        result.put("endTime", historicProcess.getEndTime() != null ? historicProcess.getEndTime().toString() : null);
        result.put("durationInMillis", historicProcess.getDurationInMillis());
        result.put("activities", activityList);

        return result;
    }
}
