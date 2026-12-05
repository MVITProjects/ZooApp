package com.zoo.zooapp.continent.infrastructure.adapter.in.rest.mapper;

import com.zoo.zooapp.continent.application.command.CreateContinentCommand;
import com.zoo.zooapp.continent.application.command.DeleteContinentCommand;
import com.zoo.zooapp.continent.application.command.UpdateContinentCommand;
import com.zoo.zooapp.continent.application.query.GetContinentQuery;
import com.zoo.zooapp.continent.application.query.ListContinentsQuery;
import com.zoo.zooapp.continent.domain.model.Continent;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto.ContinentRequest;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto.ContinentResponse;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ContinentRestMapper {

    public ContinentResponse toResponse(Continent continent) {
        return new ContinentResponse(continent.getId(), continent.getName());
    }

    public CreateContinentCommand toCreateCommand(ContinentRequest request) {
        return new CreateContinentCommand(request.name());
    }

    public UpdateContinentCommand toUpdateCommand(UUID id, ContinentRequest request) {
        return new UpdateContinentCommand(id, request.name());
    }

    public DeleteContinentCommand toDeleteCommand(UUID id) {
        return new DeleteContinentCommand(id);
    }

    public GetContinentQuery toGetQuery(UUID id) {
        return new GetContinentQuery(id);
    }

    public ListContinentsQuery toListQuery() {
        return new ListContinentsQuery();
    }
}
