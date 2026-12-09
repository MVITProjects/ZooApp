package com.zooapp.continent.infrastructure.adapter.out.persistence.adapter;

import com.zooapp.continent.infrastructure.adapter.out.persistence.entity.ContinentEntity;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import org.springframework.data.jpa.repository.JpaRepository;

interface ContinentJpaRepository extends JpaRepository<ContinentEntity, UUID> {

    Optional<ContinentEntity> findByIdAndDeletedAtIsNull(UUID id);

    List<ContinentEntity> findAllByDeletedAtIsNullOrderByNameAsc();

    boolean existsByNameIgnoreCaseAndDeletedAtIsNull(String name);

    boolean existsByNameIgnoreCaseAndDeletedAtIsNullAndIdNot(String name, UUID id);
}
