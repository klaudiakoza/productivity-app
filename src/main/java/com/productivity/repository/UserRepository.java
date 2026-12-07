package com.productivity.repository;

import com.productivity.model.User;

import javax.lang.model.type.ArrayType;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.UUID;

public class UserRepository {
    private ArrayList<User> users = new ArrayList<>();
    private final Path dataDirectory;
    private final Path usersFile;

    public UserRepository(Path dataDirectory) {
        this.dataDirectory = dataDirectory;
        usersFile = dataDirectory.resolve("users.dat");
    }

    public void loadUsers() throws IOException {
        if (Files.notExists(usersFile)) {
            return;
        }

        ArrayList<User> userArrayList = new ArrayList<>();
        try(ObjectInputStream input = new ObjectInputStream(
                Files.newInputStream(usersFile))) {
            Object savedData = input.readObject();
            if (!(savedData instanceof ArrayList<?>)) {
                throw new IOException("Invalid saved user list.");
            }
            for (Object item : (ArrayList<?>) savedData) {
                if (!(item instanceof User)) {
                    throw new IOException(
                            "The saved user file contains an invalid user."
                    );
                }
                userArrayList.add((User) item);
            }
        } catch (ClassNotFoundException exception) {
            throw new IOException("Unable to read the saved users.", exception);
        }
        users.clear();
        users.addAll(userArrayList);
    }

    public void saveUsers() throws IOException {
        Files.createDirectories(usersFile.getParent());
        Path temporaryFile = usersFile.resolveSibling("users.dat.tmp");
        try {
            try (ObjectOutputStream output = new ObjectOutputStream(
                    Files.newOutputStream(temporaryFile))) {
                output.writeObject(users);
            }
            Files.move(temporaryFile, usersFile, StandardCopyOption.REPLACE_EXISTING);
        } finally {
            Files.deleteIfExists(temporaryFile);
        }
    }

    public User createUser(String username) throws IOException {
        if (username == null || username.trim().isEmpty()) {
            throw new IllegalArgumentException("Please enter a username.");
        }
        String cleanedUsername = username.trim();
        for (User user : users) {
            if (user.getUsername().equalsIgnoreCase(cleanedUsername)) {
                throw new IllegalArgumentException("That username already exists.");
            }
        }
        User newUser = new User(cleanedUsername);
        users.add(newUser);
        try {
            saveUsers();
        } catch (IOException exception) {
            users.remove(newUser);
            throw exception;
        }
        return newUser;
    }

    public void removeUser(UUID id) throws IOException {
        for (int index = 0; index < users.size(); index++) {
            if (users.get(index).getId().equals(id)) {
                User removedUser = users.remove(index);
                try {
                    saveUsers();
                } catch (IOException exception) {
                    users.add(index, removedUser);
                    throw exception;
                }
                try {
                    TaskFileStorage.deleteTasks(TaskRepository.taskFileFor(dataDirectory, id));
                } catch (IOException exception) {
                    users.add(index, removedUser);
                    try {
                        saveUsers();
                    } catch (IOException rollbackException) {
                        users.remove(index);
                        exception.addSuppressed(rollbackException);
                    }
                    throw exception;
                }
                return;
            }
        }
    }

    public ArrayList<User> getAllUsers() {
        return new ArrayList<>(users);
    }
}
