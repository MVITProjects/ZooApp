package com.zoo.zooapp.continent.application.port.in;

import java.util.UUID;

public record UpdateContinentCommand(UUID id, String name) {
}
