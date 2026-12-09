package com.zooapp.continent.application.port.in;

import com.zooapp.continent.application.query.ListContinentsQuery;
import com.zooapp.continent.domain.model.Continent;
import java.util.List;

public interface ListContinentsUseCase {

    List<Continent> execute(ListContinentsQuery query);
}
