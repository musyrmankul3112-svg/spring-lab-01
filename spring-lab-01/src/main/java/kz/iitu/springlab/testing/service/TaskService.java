package kz.iitu.springlab.testing.service;

import kz.iitu.springlab.testing.entity.Task;
import kz.iitu.springlab.testing.repository.TaskRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@Service
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    public Task createTask(String title) {
        Task task = new Task(title);
        return taskRepository.save(task);
    }

    public Task findTaskById(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task with id " + id + " not found"
                ));
    }

    public List<Task> getAllTasks() {
        return taskRepository.findAll();
    }

    public Task updateCompletionStatus(Long id, boolean completed) {
        Task task = findTaskById(id);
        task.setCompleted(completed);
        return taskRepository.save(task);
    }

    public void deleteTask(Long id) {
        Task task = findTaskById(id);
        taskRepository.delete(task);
    }
}