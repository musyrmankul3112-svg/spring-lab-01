package kz.iitu.springlab.testing.repository;

import kz.iitu.springlab.testing.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
}