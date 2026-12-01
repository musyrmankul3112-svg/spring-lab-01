package kz.iitu.springlab.testing.service;

import kz.iitu.springlab.testing.entity.Task;
import kz.iitu.springlab.testing.repository.TaskRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    private Task task;

    @BeforeEach
    void setUp() {
        task = new Task("Finish laboratory work");
    }

    @Test
    void createTask_shouldSaveAndReturnTask() {
        when(taskRepository.save(any(Task.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Task result = taskService.createTask("Finish laboratory work");

        assertNotNull(result);
        assertEquals("Finish laboratory work", result.getTitle());
        assertFalse(result.isCompleted());
        assertNotNull(result.getCreatedAt());
        verify(taskRepository).save(any(Task.class));
    }

    @Test
    void findTaskById_shouldReturnTaskWhenItExists() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        Task result = taskService.findTaskById(1L);

        assertSame(task, result);
        verify(taskRepository).findById(1L);
    }

    @Test
    void findTaskById_shouldReturnNotFoundWhenTaskDoesNotExist() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> taskService.findTaskById(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(taskRepository).findById(99L);
    }

    @Test
    void getAllTasks_shouldReturnTasksFromRepository() {
        when(taskRepository.findAll()).thenReturn(List.of(task));

        List<Task> result = taskService.getAllTasks();

        assertEquals(1, result.size());
        assertSame(task, result.get(0));
        verify(taskRepository).findAll();
    }

    @Test
    void updateCompletionStatus_shouldChangeAndSaveTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(task)).thenReturn(task);

        Task result = taskService.updateCompletionStatus(1L, true);

        assertTrue(result.isCompleted());
        verify(taskRepository).findById(1L);
        verify(taskRepository).save(task);
    }

    @Test
    void deleteTask_shouldDeleteExistingTask() {
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.deleteTask(1L);

        verify(taskRepository).findById(1L);
        verify(taskRepository).delete(task);
    }

    @Test
    void deleteTask_shouldReturnNotFoundWhenTaskDoesNotExist() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        ResponseStatusException exception = assertThrows(
                ResponseStatusException.class,
                () -> taskService.deleteTask(99L)
        );

        assertEquals(HttpStatus.NOT_FOUND, exception.getStatusCode());
        verify(taskRepository).findById(99L);
        verify(taskRepository, never()).delete(any(Task.class));
    }
}