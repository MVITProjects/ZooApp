package com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.repository;

import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.entity.ContinentJpaEntity;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;
import java.util.UUID;

public interface SpringDataContinentRepository extends JpaRepository<ContinentJpaEntity, UUID> {

    boolean existsByNameIgnoreCase(String name);

    Optional<ContinentJpaEntity> findByNameIgnoreCase(String name);
}
