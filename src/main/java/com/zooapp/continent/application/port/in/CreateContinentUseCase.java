package com.zooapp.continent.application.port.in;

import com.zooapp.continent.domain.model.Continent;
import com.zooapp.continent.application.command.CreateContinentCommand;

public interface CreateContinentUseCase {

    Continent execute(CreateContinentCommand command);
}
