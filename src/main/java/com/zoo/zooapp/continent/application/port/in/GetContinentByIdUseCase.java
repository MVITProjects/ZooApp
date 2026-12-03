package com.zoo.zooapp.continent.application.port.in;

import com.zoo.zooapp.continent.domain.model.Continent;

import java.util.UUID;

public interface GetContinentByIdUseCase {

    Continent getById(UUID id);
}
