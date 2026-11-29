package kz.iitu.springlab.testing.repository;

import kz.iitu.springlab.testing.entity.Task;
import kz.iitu.springlab.testing.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;

import static org.junit.jupiter.api.Assertions.*;

@DataJpaTest(properties = {
        "spring.flyway.enabled=false",
        "spring.jpa.hibernate.ddl-auto=create-drop"
})
class TaskRepositoryTest {

    @Autowired
    private TaskRepository taskRepository;

    @Test
    void shouldSaveAndRetrieveTasks() {
        Task firstTask = taskRepository.saveAndFlush(
                new Task("Prepare laboratory")
        );

        Task secondTask = new Task("Submit laboratory");
        secondTask.setCompleted(true);
        taskRepository.saveAndFlush(secondTask);

        Task foundFirst = taskRepository.findById(firstTask.getId())
                .orElseThrow();

        Task foundSecond = taskRepository.findById(secondTask.getId())
                .orElseThrow();

        assertEquals("Prepare laboratory", foundFirst.getTitle());
        assertFalse(foundFirst.isCompleted());

        assertEquals("Submit laboratory", foundSecond.getTitle());
        assertTrue(foundSecond.isCompleted());

        assertEquals(2, taskRepository.count());
    }
}