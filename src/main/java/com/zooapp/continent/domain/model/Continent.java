package com.zooapp.continent.domain.model;

import com.zooapp.continent.domain.valueobject.ContinentName;
import java.time.Instant;
import java.util.Objects;
import java.util.UUID;

public class Continent {

    private final UUID id;
    private ContinentName name;
    private final Instant createdAt;
    private final Instant updatedAt;
    private Instant deletedAt;

    private Continent(UUID id, ContinentName name, Instant createdAt, Instant updatedAt, Instant deletedAt) {
        this.id = id;
        this.name = Objects.requireNonNull(name, "name");
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
        this.deletedAt = deletedAt;
    }

    public static Continent create(ContinentName name) {
        return new Continent(null, name, null, null, null);
    }

    public static Continent restore(UUID id, ContinentName name, Instant createdAt, Instant updatedAt, Instant deletedAt) {
        return new Continent(id, name, createdAt, updatedAt, deletedAt);
    }

    public void rename(ContinentName newName) {
        this.name = Objects.requireNonNull(newName, "newName");
    }

    public void markDeleted() {
        if (deletedAt == null) {
            this.deletedAt = Instant.now();
        }
    }

    public boolean isDeleted() {
        return deletedAt != null;
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) {
            return true;
        }
        if (!(o instanceof Continent other)) {
            return false;
        }
        return id != null && id.equals(other.id);
    }

    @Override
    public int hashCode() {
        return id != null ? id.hashCode() : System.identityHashCode(this);
    }

    public UUID getId() { return id; }
    public String getName() { return name.value(); }
    public ContinentName getContinentName() { return name; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
    public Instant getDeletedAt() { return deletedAt; }
}
