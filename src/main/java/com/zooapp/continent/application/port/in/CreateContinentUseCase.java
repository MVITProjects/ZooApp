package com.zooapp.continent.application.port.in;

import com.zooapp.continent.application.command.CreateContinentCommand;
import com.zooapp.continent.domain.model.Continent;

public interface CreateContinentUseCase {
    Continent create(CreateContinentCommand command);
}
