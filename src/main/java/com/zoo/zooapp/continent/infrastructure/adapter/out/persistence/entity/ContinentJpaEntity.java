package com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

import java.util.UUID;

@Entity
@Table(name = "continent")
public class ContinentJpaEntity {

    @Id
    @Column(name = "id_continent", nullable = false, updatable = false)
    private UUID id;

    @Column(name = "continent_name", nullable = false, length = 20)
    private String name;

    protected ContinentJpaEntity() {
    }

    public ContinentJpaEntity(UUID id, String name) {
        this.id = id;
        this.name = name;
    }

    public UUID getId() {
        return id;
    }

    public void setId(UUID id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }
}
