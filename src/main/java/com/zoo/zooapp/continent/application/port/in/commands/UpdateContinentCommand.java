package com.zoo.zooapp.continent.application.port.in.commands;

import java.util.UUID;

public record UpdateContinentCommand(UUID id, String name) {
}
