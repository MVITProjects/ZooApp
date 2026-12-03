package com.zoo.zooapp.continent.infrastructure.config;

import com.zoo.zooapp.continent.application.port.out.ContinentRepositoryPort;
import com.zoo.zooapp.continent.application.service.ContinentService;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.mapper.ContinentRestMapper;
import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.adapter.ContinentPersistenceAdapter;
import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.mapper.ContinentPersistenceMapper;
import com.zoo.zooapp.continent.infrastructure.adapter.out.persistence.repository.SpringDataContinentRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ContinentConfig {

    @Bean
    public ContinentPersistenceMapper continentPersistenceMapper() {
        return new ContinentPersistenceMapper();
    }

    @Bean
    public ContinentRepositoryPort continentRepositoryPort(
            SpringDataContinentRepository jpaRepository,
            ContinentPersistenceMapper persistenceMapper) {
        return new ContinentPersistenceAdapter(jpaRepository, persistenceMapper);
    }

    @Bean
    public ContinentService continentService(ContinentRepositoryPort continentRepositoryPort) {
        return new ContinentService(continentRepositoryPort);
    }

    @Bean
    public ContinentRestMapper continentRestMapper() {
        return new ContinentRestMapper();
    }
}
