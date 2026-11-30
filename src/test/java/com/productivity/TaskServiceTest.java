package com.productivity;

import com.productivity.model.Task;
import com.productivity.repository.TaskRepository;
import com.productivity.service.TaskService;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

public class TaskServiceTest {
    private final TaskRepository repository = new TaskRepository();
    private final TaskService service = new TaskService(repository);
    private final LocalDate dueDate = LocalDate.of(2026, 12, 5);

    private Task addHomework() {
        service.addTask("Homework", "Study Java", "School", "High", dueDate);
        return service.getAllTasks().getLast();
    }

    @Test
    void completingDuplicateTitleChangesOnlySelectedTask() {
        Task first = addHomework();
        Task second = addHomework();

        assertNotEquals(first.getId(), second.getId());
        service.markTaskCompleted(second.getId(), true);

        assertFalse(first.isCompleted());
        assertTrue(second.isCompleted());
    }

    @Test
    void editingDuplicateTitlePreservesIdentityAndCategoryGroups() {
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
    void removingDuplicateTitleDeletesOnlySelectedTask() {
        Task first = addHomework();
        Task second = addHomework();

        service.deleteTask(second.getId());

        assertEquals(1, service.getAllTasks().size());
        assertSame(first, service.getAllTasks().getFirst());
        assertNull(repository.findTaskById(second.getId()));
        assertSame(first, service.getTasksByCategory("School").getFirst());
    }

    @Test
    void unknownIdDoesNotChangeOtherTasks() {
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
