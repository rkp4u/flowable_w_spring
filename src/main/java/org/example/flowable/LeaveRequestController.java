package org.example.flowable;

import lombok.RequiredArgsConstructor;
import org.flowable.engine.RuntimeService;
import org.flowable.engine.TaskService;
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

    @PostMapping("/leave-request")
    public Map<String, String> startLeaveRequest(@RequestBody Map<String, String> request) {
        Map<String, Object> variables = new HashMap<>();
        variables.put("employeeName", request.get("employeeName"));
        variables.put("reason", request.get("reason"));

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
}
