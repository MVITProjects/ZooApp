package com.zoo.zooapp.continent.application.port.in;

import com.zoo.zooapp.continent.application.port.in.commands.CreateContinentCommand;
import com.zoo.zooapp.continent.domain.model.Continent;

public interface CreateContinentUseCase {

    Continent create(CreateContinentCommand command);
}
