package com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.adapter;

import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.entity.ContinentEntity;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ContinentJpaRepository extends JpaRepository<ContinentEntity, UUID> {

    boolean existsByNameIgnoreCase(String name);

    boolean existsByNameIgnoreCaseAndIdNot(String name, UUID id);
}
