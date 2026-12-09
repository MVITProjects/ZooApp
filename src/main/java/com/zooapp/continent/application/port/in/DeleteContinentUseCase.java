package com.zooapp.continent.application.port.in;

import com.zooapp.continent.application.command.DeleteContinentCommand;

public interface DeleteContinentUseCase {

    void execute(DeleteContinentCommand command);
}
