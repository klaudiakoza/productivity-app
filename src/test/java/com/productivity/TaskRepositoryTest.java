package com.productivity;

import com.productivity.model.Task;
import com.productivity.model.User;
import com.productivity.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

public class TaskRepositoryTest {
    @TempDir
    Path dataDirectory;

    @Test
    void addTaskStoresTaskInBothLists() {
        TaskRepository repository =
                new TaskRepository(new User("Test User"), dataDirectory);
        Task task = new Task("Homework", "Work on Project", "School", "High",
                LocalDate.of(2026, 12, 10));

        repository.addTask(task);

        assertEquals(List.of(task), repository.getAllTasks());
        assertEquals(List.of(task), repository.getTasksByCategory("School"));
    }

    @Test
    void findTaskByIdReturnsCorrectTaskWithDuplicateTitles() {
        TaskRepository repository =
                new TaskRepository(new User("Test User"), dataDirectory);
        Task task1 = new Task("Homework", "Work on Project", "School", "Low",
                LocalDate.of(2026, 12, 10));
        Task task2 = new Task("Homework", "Turn in stats project", "School", "High",
                LocalDate.of(2026, 12, 9));

        repository.addTask(task1);
        repository.addTask(task2);

        Task foundTask = repository.findTaskById(task2.getId());
        assertSame(task2, foundTask);
    }
}