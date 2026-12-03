package com.zoo.zooapp.continent.application.port.in;

import com.zoo.zooapp.continent.application.port.in.queries.ListContinentsQuery;
import com.zoo.zooapp.continent.domain.model.Continent;

import java.util.List;

public interface ListContinentsUseCase {

    List<Continent> listAll(ListContinentsQuery query);
}
