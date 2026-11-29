package kz.iitu.springlab.testing.integration;

import kz.iitu.springlab.testing.entity.Task;
import kz.iitu.springlab.testing.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;
import org.testcontainers.junit.jupiter.Container;
import org.testcontainers.junit.jupiter.Testcontainers;
import org.testcontainers.postgresql.PostgreSQLContainer;

import static org.junit.jupiter.api.Assertions.*;

@Testcontainers
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.MOCK)
class TaskPostgresIntegrationTest {

    @Container
    static final PostgreSQLContainer postgres =
            new PostgreSQLContainer("postgres:16-alpine")
                    .withDatabaseName("spring_lab_test")
                    .withUsername("test")
                    .withPassword("test");

    @Autowired
    private TaskRepository taskRepository;

    @DynamicPropertySource
    static void configureDatabase(DynamicPropertyRegistry registry) {
        registry.add("spring.datasource.url", postgres::getJdbcUrl);
        registry.add("spring.datasource.username", postgres::getUsername);
        registry.add("spring.datasource.password", postgres::getPassword);
    }

    @Test
    void shouldSaveTaskToPostgresAndReadItBack() {
        taskRepository.deleteAll();

        Task saved = taskRepository.saveAndFlush(
                new Task("Test with PostgreSQL")
        );

        Task found = taskRepository.findById(saved.getId()).orElseThrow();

        assertNotNull(found.getId());
        assertEquals("Test with PostgreSQL", found.getTitle());
        assertFalse(found.isCompleted());
        assertNotNull(found.getCreatedAt());
    }
}