package com.zoo.zooapp.continent.application.port.in;

import com.zoo.zooapp.continent.application.command.DeleteContinentCommand;

public interface DeleteContinentUseCase {
    void delete(DeleteContinentCommand command);
}
