package com.zoo.zooapp.continent.application.port.in;

import com.zoo.zooapp.continent.application.port.in.commands.UpdateContinentCommand;
import com.zoo.zooapp.continent.domain.model.Continent;

public interface UpdateContinentUseCase {

    Continent update(UpdateContinentCommand command);
}
