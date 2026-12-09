package com.zooapp.continent.application.port.in;

import com.zooapp.continent.domain.model.Continent;
import com.zooapp.continent.application.command.UpdateContinentCommand;

public interface UpdateContinentUseCase {

    Continent execute(UpdateContinentCommand command);
}
