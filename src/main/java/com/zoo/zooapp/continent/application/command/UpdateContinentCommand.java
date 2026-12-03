package com.zoo.zooapp.continent.application.command;

import java.util.UUID;

public record UpdateContinentCommand(UUID id, String name) {
}
