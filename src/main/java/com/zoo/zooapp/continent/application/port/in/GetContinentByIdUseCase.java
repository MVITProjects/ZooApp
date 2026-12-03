package com.zoo.zooapp.continent.application.port.in;

import com.zoo.zooapp.continent.application.port.in.queries.GetContinentByIdQuery;
import com.zoo.zooapp.continent.domain.model.Continent;

public interface GetContinentByIdUseCase {

    Continent getById(GetContinentByIdQuery query);
}
