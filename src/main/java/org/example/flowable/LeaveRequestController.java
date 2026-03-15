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
                "message", "Leave request submitted successfully"
        );
    }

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

    @PostMapping("/tasks/{taskId}/complete")
    public Map<String, String> completeTask(@PathVariable String taskId) {
        taskService.complete(taskId);
        return Map.of("message", "Task completed successfully");
    }

    @GetMapping("/process/{processInstanceId}/variables")
    public Map<String, Object> getProcessVariables(@PathVariable String processInstanceId) {
        return runtimeService.getVariables(processInstanceId);
    }
}
