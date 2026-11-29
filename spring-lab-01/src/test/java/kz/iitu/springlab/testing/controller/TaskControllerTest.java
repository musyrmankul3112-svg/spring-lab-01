package kz.iitu.springlab.testing.controller;

import kz.iitu.springlab.security.SecurityConfiguration;
import kz.iitu.springlab.testing.entity.Task;
import kz.iitu.springlab.testing.service.TaskService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpStatus;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.security.test.context.support.WithMockUser;

import java.util.List;

import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(TaskController.class)
@Import(SecurityConfiguration.class)
@WithMockUser(roles = "ADMIN")
class TaskControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private TaskService taskService;

    @Test
    void getAllTasks_shouldReturnTaskList() throws Exception {
        when(taskService.getAllTasks())
                .thenReturn(List.of(new Task("Prepare laboratory")));

        mockMvc.perform(get("/api/tasks"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].title").value("Prepare laboratory"))
                .andExpect(jsonPath("$[0].completed").value(false));
    }

    @Test
    void getTaskById_shouldReturnTask() throws Exception {
        when(taskService.findTaskById(1L))
                .thenReturn(new Task("Prepare laboratory"));

        mockMvc.perform(get("/api/tasks/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Prepare laboratory"));
    }

    @Test
    void createTask_shouldReturnCreatedTask() throws Exception {
        when(taskService.createTask("Prepare laboratory"))
                .thenReturn(new Task("Prepare laboratory"));

        mockMvc.perform(post("/api/tasks")
                        .with(csrf())
                        .contentType("application/json")
                        .content("""
                                {"title":"Prepare laboratory"}
                                """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.title").value("Prepare laboratory"));
    }

    @Test
    void createTask_shouldRejectBlankTitle() throws Exception {
        mockMvc.perform(post("/api/tasks")
                        .with(csrf())
                        .contentType("application/json")
                        .content("""
                                {"title":"   "}
                                """))
                .andExpect(status().isBadRequest());
    }

    @Test
    void getTaskById_shouldReturnNotFoundWhenTaskDoesNotExist() throws Exception {
        when(taskService.findTaskById(99L))
                .thenThrow(new ResponseStatusException(
                        HttpStatus.NOT_FOUND,
                        "Task with id 99 not found"
                ));

        mockMvc.perform(get("/api/tasks/99"))
                .andExpect(status().isNotFound());
    }

    @Test
    void updateCompletion_shouldReturnUpdatedTask() throws Exception {
        Task completedTask = new Task("Prepare laboratory");
        completedTask.setCompleted(true);
        when(taskService.updateCompletionStatus(1L, true))
                .thenReturn(completedTask);

        mockMvc.perform(put("/api/tasks/1/completion")
                        .with(csrf())
                        .contentType("application/json")
                        .content("""
                                {"completed":true}
                                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.completed").value(true));
    }

    @Test
    void deleteTask_shouldReturnNoContent() throws Exception {
        mockMvc.perform(delete("/api/tasks/1").with(csrf()))
                .andExpect(status().isNoContent());
    }
}