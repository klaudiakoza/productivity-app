package com.productivity.repository;

import com.productivity.model.Task;

import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;

public class TaskFileStorage {
    // loads the tasks from the given file and checks that the saved items are valid tasks
    // Returns an empty list if the file doesn't exist
    public ArrayList<Task> loadTasks(Path file) throws IOException {
        if (Files.notExists(file)) {
            return new ArrayList<>();
        }
        ArrayList<Task> loadedTasks = new ArrayList<>();
        try (ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(file))) {
            Object savedData = input.readObject();
            if (!(savedData instanceof ArrayList<?>)) {
                throw new IOException("Invalid saved task list.");
            }
            for (Object item : (ArrayList<?>) savedData) {
                if (!(item instanceof Task)) {
                    throw new IOException(
                            "The saved file contains an invalid task."
                    );
                }
                loadedTasks.add((Task) item);
            }
        } catch (ClassNotFoundException exception) {
            throw new IOException(
                    "Unable to read the saved tasks.", exception
            );
        }
        return loadedTasks;
    }

    // saves the task list to the file; creates missing directories and writes to a temp
    // file before replacing the last save. Once done the temp file is deleted
    public void saveTasks(Path file, ArrayList<Task> tasks) throws IOException {
        Path destination = file.toAbsolutePath();
        Files.createDirectories(destination.getParent());
        Path temporaryFile = temporaryFileFor(destination);
        try {
            try (ObjectOutputStream output = new ObjectOutputStream(Files.newOutputStream(temporaryFile))) {
                output.writeObject(tasks);
            }
            Files.move(temporaryFile, destination, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    static void deleteTasks(Path file) throws IOException {
        Files.deleteIfExists(temporaryFileFor(file));
        Files.deleteIfExists(file);
    }

    private static Path temporaryFileFor(Path file) {
        return file.resolveSibling(file.getFileName() + ".tmp");
    }
}
