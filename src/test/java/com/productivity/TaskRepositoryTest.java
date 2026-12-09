package com.productivity;

import com.productivity.model.Task;
import com.productivity.model.User;
import com.productivity.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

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

    @Test
    void findTaskByIdReturnsNullForUnknownId() {
        TaskRepository repository =
                new TaskRepository(new User("Test User"), dataDirectory);
        Task task1 = new Task("Homework", "Work on Project", "School", "Low",
                LocalDate.of(2026, 12, 10));
        Task task2 = new Task("Homework", "Turn in stats project", "School", "High",
                LocalDate.of(2026, 12, 9));

        repository.addTask(task1);

        Task notFoundTask = repository.findTaskById(task2.getId());
        assertNull(notFoundTask);
    }

    @Test
    void deleteTaskRemovesOnlyTheSelectedTask() {
        TaskRepository repository =
                new TaskRepository(new User("Test User"), dataDirectory);
        Task task1 = new Task("Homework", "Work on Project", "School", "Low",
                LocalDate.of(2026, 12, 10));
        Task task2 = new Task("Homework", "Turn in stats project", "School", "High",
                LocalDate.of(2026, 12, 9));

        repository.addTask(task1);
        repository.addTask(task2);

        repository.deleteTask(task2);

        assertEquals(List.of(task1), repository.getAllTasks());
        assertEquals(List.of(task1), repository.getTasksByCategory("School"));
    }

    @Test
    void deleteTaskRemovesCategoryWhenLastTaskIsDeleted() {
        TaskRepository repository =
                new TaskRepository(new User("Test User"), dataDirectory);
        Task task1 = new Task("Homework", "Work on Project", "School", "Low",
                LocalDate.of(2026, 12, 10));

        repository.addTask(task1);

        repository.deleteTask(task1);

        assertTrue(repository.getAllTasks().isEmpty() == true);
        assertNull(repository.getTasksByCategory("School"));
    }

    @Test
    void updateTaskCategoryMovesTaskToNewGroup() {
        TaskRepository repository =
                new TaskRepository(new User("Test User"), dataDirectory);
        Task task = new Task("Homework", "Work on Project", "School", "Low",
                LocalDate.of(2026, 12, 10));

        repository.addTask(task);

        task.setCategory("Work");
        repository.updateTaskCategory(task, "School");

        assertTrue(repository.getTasksByCategory("School").isEmpty());
        assertEquals(repository.getTasksByCategory("Work"), List.of(task));
    }

    @Test
    void searchTasksRequiresEveryKeywordIgnoringCase() {
        TaskRepository repository =
                new TaskRepository(new User("Test User"), dataDirectory);
        Task task1 = new Task("Java Homework", "Read chapter 4", "School", "Low",
                LocalDate.of(2026, 12, 10));
        Task task2 = new Task("Java Quiz", "Review notes", "School", "Low",
                LocalDate.of(2026, 12, 10));

        repository.addTask(task1);
        repository.addTask(task2);

        List<Task> matches = repository.searchTasks(" JAVA chapter ");
        assertEquals(List.of(task1), matches);
    }

    @Test
    void saveAndLoadRestoresTaskAndCategory() throws IOException {
        User user = new User("Test User");
        TaskRepository repository = new TaskRepository(user, dataDirectory);
        Task task = new Task("Homework", "Work on Project", "School", "Low",
                LocalDate.of(2026, 12, 10));

        repository.addTask(task);
        repository.saveTasks();

        TaskRepository reopenedRepository = new TaskRepository(user, dataDirectory);
        reopenedRepository.loadTasks();

        assertEquals(1, reopenedRepository.getAllTasks().size());
        Task loadedTask = reopenedRepository.getAllTasks().get(0);
        assertEquals(task.getId(), loadedTask.getId());
        assertEquals(task.getTitle(), loadedTask.getTitle());
        assertEquals(List.of(loadedTask), reopenedRepository.getTasksByCategory("School"));
    }
}