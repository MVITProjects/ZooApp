package com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.entity;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;
import java.util.UUID;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Table(name = "continent", uniqueConstraints = @UniqueConstraint(name = "uq_continent_name", columnNames = "continent_name"))
@Getter
@Setter
@NoArgsConstructor
public class ContinentEntity {

    @Id
    @Column(name = "id_continent")
    private UUID id;

    @Column(name = "continent_name", nullable = false, length = 20)
    private String name;
}
