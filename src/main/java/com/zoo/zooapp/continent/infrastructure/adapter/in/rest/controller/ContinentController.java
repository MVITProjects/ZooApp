package com.zoo.zooapp.continent.infrastructure.adapter.in.rest.controller;

import com.zoo.zooapp.continent.application.port.in.CreateContinentUseCase;
import com.zoo.zooapp.continent.application.port.in.DeleteContinentUseCase;
import com.zoo.zooapp.continent.application.port.in.GetContinentUseCase;
import com.zoo.zooapp.continent.application.port.in.ListContinentsUseCase;
import com.zoo.zooapp.continent.application.port.in.UpdateContinentUseCase;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto.ContinentRequest;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.dto.ContinentResponse;
import com.zoo.zooapp.continent.infrastructure.adapter.in.rest.mapper.ContinentRestMapper;
import jakarta.validation.Valid;
import java.net.URI;
import java.util.List;
import java.util.UUID;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/continents")
public class ContinentController {

    private final CreateContinentUseCase createContinent;
    private final GetContinentUseCase getContinent;
    private final ListContinentsUseCase listContinents;
    private final UpdateContinentUseCase updateContinent;
    private final DeleteContinentUseCase deleteContinent;
    private final ContinentRestMapper mapper;

    public ContinentController(CreateContinentUseCase createContinent,
                               GetContinentUseCase getContinent,
                               ListContinentsUseCase listContinents,
                               UpdateContinentUseCase updateContinent,
                               DeleteContinentUseCase deleteContinent,
                               ContinentRestMapper mapper) {
        this.createContinent = createContinent;
        this.getContinent = getContinent;
        this.listContinents = listContinents;
        this.updateContinent = updateContinent;
        this.deleteContinent = deleteContinent;
        this.mapper = mapper;
    }

    @PostMapping
    public ResponseEntity<ContinentResponse> create(@Valid @RequestBody ContinentRequest request) {
        ContinentResponse body = mapper.toResponse(
                createContinent.create(mapper.toCreateCommand(request)));
        return ResponseEntity.created(URI.create("/api/continents/" + body.id())).body(body);
    }

    @GetMapping("/{id}")
    public ContinentResponse get(@PathVariable UUID id) {
        return mapper.toResponse(getContinent.get(mapper.toGetQuery(id)));
    }

    @GetMapping
    public List<ContinentResponse> list() {
        return listContinents.list(mapper.toListQuery()).stream().map(mapper::toResponse).toList();
    }

    @PutMapping("/{id}")
    public ContinentResponse update(@PathVariable UUID id, @Valid @RequestBody ContinentRequest request) {
        return mapper.toResponse(updateContinent.update(mapper.toUpdateCommand(id, request)));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        deleteContinent.delete(mapper.toDeleteCommand(id));
        return ResponseEntity.noContent().build();
    }
}
