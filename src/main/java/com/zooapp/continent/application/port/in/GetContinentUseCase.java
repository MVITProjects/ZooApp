package com.zooapp.continent.application.port.in;

import com.zooapp.continent.application.query.GetContinentQuery;
import com.zooapp.continent.domain.model.Continent;

public interface GetContinentUseCase {
    Continent get(GetContinentQuery query);
}
