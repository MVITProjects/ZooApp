package com.zoo.zooapp.continent.application.port.in;

import com.zoo.zooapp.continent.application.query.GetContinentQuery;
import com.zoo.zooapp.continent.domain.model.Continent;

public interface GetContinentUseCase {
    Continent get(GetContinentQuery query);
}
