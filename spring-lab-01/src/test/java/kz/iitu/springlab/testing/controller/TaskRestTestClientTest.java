package kz.iitu.springlab.testing.controller;

import kz.iitu.springlab.testing.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.client.RestTestClient;

import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskRestTestClientTest {

    @Mock
    private TaskService taskService;

    private RestTestClient restTestClient;

    @BeforeEach
    void setUp() {
        restTestClient = RestTestClient
                .bindToController(new TaskController(taskService))
                .build();
    }

    @Test
    void getTask_shouldReturnTaskBody() {
        when(taskService.findTaskById(1L))
                .thenReturn(new kz.iitu.springlab.testing.entity.Task("Read lab"));

        restTestClient.get()
                .uri("/api/tasks/1")
                .exchange()
                .expectStatus().isOk()
                .expectBody()
                .jsonPath("$.title").isEqualTo("Read lab");
    }

    @Test
    void createTask_shouldReturnCreatedStatusAndBody() {
        when(taskService.createTask("Read lab"))
                .thenReturn(new kz.iitu.springlab.testing.entity.Task("Read lab"));

        restTestClient.post()
                .uri("/api/tasks")
                .contentType(MediaType.APPLICATION_JSON)
                .body("""
                        {"title":"Read lab"}
                        """)
                .exchange()
                .expectStatus().isCreated()
                .expectBody()
                .jsonPath("$.title").isEqualTo("Read lab");
    }
}