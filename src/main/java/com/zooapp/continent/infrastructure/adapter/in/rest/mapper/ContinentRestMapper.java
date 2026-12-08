package com.zooapp.continent.infrastructure.adapter.in.rest.mapper;

import com.zooapp.continent.application.command.*;
import com.zooapp.continent.application.query.*;
import com.zooapp.continent.domain.model.Continent;
import com.zooapp.continent.infrastructure.adapter.in.rest.dto.*;
import java.util.UUID;
import org.springframework.stereotype.Component;

@Component
public class ContinentRestMapper {

    public CreateContinentCommand toCreateCommand(ContinentRequest r) { return new CreateContinentCommand(r.name()); }
    public UpdateContinentCommand toUpdateCommand(UUID id, ContinentRequest r) { return new UpdateContinentCommand(id, r.name()); }
    public DeleteContinentCommand toDeleteCommand(UUID id) { return new DeleteContinentCommand(id); }
    public GetContinentQuery toGetQuery(UUID id) { return new GetContinentQuery(id); }
    public ListContinentsQuery toListQuery() { return new ListContinentsQuery(); }

    public ContinentResponse toResponse(Continent c) {
        return new ContinentResponse(c.id(), c.name(), c.createdAt(), c.updatedAt());
    }
}
