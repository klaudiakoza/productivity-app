package com.productivity;

import com.productivity.model.Task;
import com.productivity.model.User;
import com.productivity.repository.TaskRepository;
import com.productivity.service.TaskService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class TaskServiceTest {
    @TempDir
    Path dataDirectory;

    private TaskRepository repository;
    private TaskService service;

    @BeforeEach
    void setUp() {
        User testUser = new User("Test User");
        repository = new TaskRepository(testUser, dataDirectory);
        service = new TaskService(repository);
    }
    private final LocalDate dueDate = LocalDate.of(2026, 12, 5);

    private Task addHomework() throws IOException {
        service.addTask("Homework", "Study Java", "School", "High", dueDate);
        return service.getAllTasks().getLast();
    }

    @Test
    void completingDuplicateTitleChangesOnlySelectedTask() throws IOException {
        Task first = addHomework();
        Task second = addHomework();

        assertNotEquals(first.getId(), second.getId());
        service.markTaskCompleted(second.getId(), true);

        assertFalse(first.isCompleted());
        assertTrue(second.isCompleted());
    }

    @Test
    void editingDuplicateTitlePreservesIdentityAndCategoryGroups() throws IOException {
        Task first = addHomework();
        Task second = addHomework();
        UUID originalId = second.getId();

        service.updateTask(originalId, "Updated homework", "New description",
                "Work", "Low", dueDate.plusDays(1));

        assertEquals("Homework", first.getTitle());
        assertEquals("School", first.getCategory());
        assertEquals("Updated homework", second.getTitle());
        assertEquals("New description", second.getDescription());
        assertEquals("Low", second.getPriority());
        assertEquals(dueDate.plusDays(1), second.getDueDate());
        assertEquals(originalId, second.getId());
        assertEquals(1, service.getTasksByCategory("School").size());
        assertSame(first, service.getTasksByCategory("School").getFirst());
        assertSame(second, service.getTasksByCategory("Work").getFirst());
    }

    @Test
    void removingDuplicateTitleDeletesOnlySelectedTask() throws IOException {
        Task first = addHomework();
        Task second = addHomework();

        service.deleteTask(second.getId());

        assertEquals(1, service.getAllTasks().size());
        assertSame(first, service.getAllTasks().getFirst());
        assertNull(repository.findTaskById(second.getId()));
        assertSame(first, service.getTasksByCategory("School").getFirst());
    }

    @Test
    void unknownIdDoesNotChangeOtherTasks() throws IOException {
        Task task = addHomework();
        UUID unknownId = UUID.randomUUID();

        service.markTaskCompleted(unknownId, true);
        service.updateTask(unknownId, "Changed", "", "Work", "Low", dueDate);
        service.deleteTask(unknownId);

        assertFalse(task.isCompleted());
        assertEquals("Homework", task.getTitle());
        assertEquals(1, service.getAllTasks().size());
    }
}
