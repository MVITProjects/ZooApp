package com.zooapp.continent.application.port.in;

import com.zooapp.continent.application.command.UpdateContinentCommand;
import com.zooapp.continent.domain.model.Continent;

public interface UpdateContinentUseCase {
    Continent update(UpdateContinentCommand command);
}
