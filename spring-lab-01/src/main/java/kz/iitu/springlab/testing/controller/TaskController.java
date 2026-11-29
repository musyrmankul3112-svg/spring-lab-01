package kz.iitu.springlab.testing.controller;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import kz.iitu.springlab.testing.entity.Task;
import kz.iitu.springlab.testing.service.TaskService;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskService taskService;

    public TaskController(TaskService taskService) {
        this.taskService = taskService;
    }

    @PostMapping
    public ResponseEntity<Task> createTask(
            @Valid @RequestBody CreateTaskRequest request
    ) {
        Task task = taskService.createTask(request.title());

        return ResponseEntity
                .created(URI.create("/api/tasks/" + task.getId()))
                .body(task);
    }

    @GetMapping
    public List<Task> getAllTasks() {
        return taskService.getAllTasks();
    }

    @GetMapping("/{id}")
    public Task getTaskById(@PathVariable Long id) {
        return taskService.findTaskById(id);
    }

    @PutMapping("/{id}/completion")
    public Task updateCompletion(
            @PathVariable Long id,
            @RequestBody UpdateCompletionRequest request
    ) {
        return taskService.updateCompletionStatus(id, request.completed());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteTask(@PathVariable Long id) {
        taskService.deleteTask(id);
        return ResponseEntity.noContent().build();
    }

    public record CreateTaskRequest(@NotBlank String title) {
    }

    public record UpdateCompletionRequest(boolean completed) {
    }
}