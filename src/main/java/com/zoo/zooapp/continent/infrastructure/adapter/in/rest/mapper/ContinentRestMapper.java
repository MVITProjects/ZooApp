package com.zoo.zooapp.continent.infrastructure.adapter.in.rest.mapper;

import com.zoo.zooapp.continent.application.port.in.commands.CreateContinentCommand;
import com.zoo.zooapp.continent.application.port.in.commands.UpdateContinentCommand;
import com.zoo.zooapp.continent.application.port.in.queries.GetContinentByIdQuery;
import com.zoo.zooapp.continent.application.port.in.queries.ListContinentsQuery;
import com.zoo.zooapp.continent.domain.model.Continent;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto.ContinentResponse;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto.CreateContinentRequest;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto.UpdateContinentRequest;

import java.util.UUID;

public class ContinentRestMapper {

    public CreateContinentCommand toCreateCommand(CreateContinentRequest request) {
        return new CreateContinentCommand(request.name());
    }

    public UpdateContinentCommand toUpdateCommand(UUID id, UpdateContinentRequest request) {
        return new UpdateContinentCommand(id, request.name());
    }

    public GetContinentByIdQuery toGetByIdQuery(UUID id) {
        return new GetContinentByIdQuery(id);
    }

    public ListContinentsQuery toListQuery() {
        return new ListContinentsQuery();
    }

    public ContinentResponse toResponse(Continent continent) {
        return new ContinentResponse(continent.getId(), continent.getName());
    }
}
