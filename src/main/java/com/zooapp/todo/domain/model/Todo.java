package com.zooapp.todo.domain.model;

import com.zooapp.todo.domain.valueobject.TodoName;
import java.time.Instant;
import java.util.UUID;

public final class Todo {

    private final UUID id;
    private TodoName name;
    private boolean done;
    private final Instant createdAt;
    private final Instant updatedAt;
    private Instant deletedAt;

    private Todo(UUID id, TodoName name, boolean done, Instant createdAt, Instant updatedAt, Instant deletedAt) {
        this.id = id;
        this.name = name;
        this.done = done;
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public static Todo create(String name) {
        return new Todo(null, TodoName.of(name), false, null, null, null);
    }

    public static Todo reconstitute(UUID id, String name, boolean done, Instant createdAt, Instant updatedAt,
                                    Instant deletedAt) {
        return new Todo(id, TodoName.of(name), done, createdAt, updatedAt, deletedAt);
    }

    public void rename(String newName) {
        this.name = TodoName.of(newName);
    }

    public void markDone() {
        this.done = true;
    }

    public void markUndone() {
        this.done = false;
    }

    public void delete(Instant now) {
        this.deletedAt = now;
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    public UUID getId() {
        return id;
    }

    public String getName() {
        return name.value();
    }

    public boolean isDone() {
        return done;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }

    public Instant getUpdatedAt() {
        return updatedAt;
    }

    public Instant getDeletedAt() {
        return deletedAt;
    }
}
